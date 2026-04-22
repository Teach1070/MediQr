package com.medimanager.service;

import com.medimanager.model.Prescription;
import com.medimanager.model.PrescriptionItem;
import com.medimanager.model.PrescriptionStatus;
import com.medimanager.repository.DatabaseConnection;
import com.medimanager.repository.DatabaseInitializer;
import com.medimanager.repository.PrescriptionItemRepository;
import com.medimanager.repository.PrescriptionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PrescriptionServiceTest {

    private PrescriptionService service;
    private PrescriptionRepository prescriptionRepository;
    private PrescriptionItemRepository prescriptionItemRepository;

    @BeforeEach
    void setUp() {
        DatabaseConnection.setTestDatabasePath("data/mediqr_test.db");
        DatabaseInitializer.resetDatabase();
        service = new PrescriptionService();
        prescriptionRepository = new PrescriptionRepository();
        prescriptionItemRepository = new PrescriptionItemRepository();
    }

    @Test
    void createPrescription_persistsPrescriptionAndItems() throws SQLException {
        Prescription prescription = new Prescription();
        prescription.setPatientSsn("187065432109876");
        prescription.setDoctorRpps("12345678901");
        prescription.setIssueDate(LocalDateTime.of(2026, 4, 13, 9, 0));
        prescription.setExpirationDate(LocalDateTime.of(2026, 7, 13, 9, 0));
        prescription.setStatus(PrescriptionStatus.ACTIVE);
        prescription.setGlobalComment("Service test");

        PrescriptionItem firstItem = createItem(1, 10, "1 comprime matin");
        PrescriptionItem secondItem = createItem(7, 30, "1 gelule soir");

        Prescription created = service.createPrescription(prescription, List.of(firstItem, secondItem));

        assertNotNull(created.getId());
        assertNotNull(created.getNumber());
        assertTrue(created.getNumber().matches("RX-2025-\\d{6}"));

        Prescription storedPrescription = prescriptionRepository.findByNumber(created.getNumber());
        assertNotNull(storedPrescription);
        assertEquals("187065432109876", storedPrescription.getPatientSsn());

        List<PrescriptionItem> storedItems = prescriptionItemRepository.findByPrescriptionId(created.getId());
        assertEquals(2, storedItems.size());
        assertTrue(storedItems.stream().allMatch(item -> created.getId().equals(item.getPrescriptionId())));
        assertTrue(storedItems.stream().anyMatch(item -> item.getMedicineId() == 1));
        assertTrue(storedItems.stream().anyMatch(item -> item.getMedicineId() == 7));
    }

    @Test
    void createPrescription_rollsBackWhenOneItemIsInvalid() throws SQLException {
        int historySizeBefore = service.getPatientHistory("187065432109876").size();

        Prescription prescription = new Prescription();
        prescription.setPatientSsn("187065432109876");
        prescription.setDoctorRpps("12345678901");

        PrescriptionItem validItem = createItem(1, 5, "Valid item");
        PrescriptionItem invalidItem = createItem(2, 0, "Invalid quantity");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.createPrescription(prescription, List.of(validItem, invalidItem))
        );

        assertEquals("Prescription item prescribed quantity must be positive", exception.getMessage());
        assertEquals(historySizeBefore, service.getPatientHistory("187065432109876").size());
    }

    @Test
    void getPatientHistory_returnsExistingPatientPrescriptions() {
        List<Prescription> history = service.getPatientHistory("187065432109876");

        assertEquals(2, history.size());
        assertEquals("ORD-2026-000001", history.get(0).getNumber());
        assertEquals("ORD-2026-000005", history.get(1).getNumber());
    }

    @Test
    void getPrescriptionByNumber_returnsMatchingPrescription() {
        Prescription prescription = service.getPrescriptionByNumber("ORD-2026-000003");

        assertNotNull(prescription);
        assertEquals("387065432109878", prescription.getPatientSsn());
        assertEquals("12345678901", prescription.getDoctorRpps());
    }

    @Test
    void generateUniquePrescriptionNumber_returnsPlanFormatAndUniqueValue() {
        String firstNumber = service.generateUniquePrescriptionNumber();
        String secondNumber = service.generateUniquePrescriptionNumber();

        assertTrue(firstNumber.matches("RX-2025-\\d{6}"));
        assertTrue(secondNumber.matches("RX-2025-\\d{6}"));
        assertFalse(firstNumber.equals(secondNumber));
        assertNull(service.getPrescriptionByNumber(firstNumber));
    }

    @Test
    void createThreePrescriptions_supportsRepeatedCreationsAndDefaultExpiration() {
        Prescription first = createHeader("487065432109879", "12345678901",
                LocalDateTime.of(2026, 4, 15, 9, 0), "Prescription 1");
        Prescription second = createHeader("587065432109880", "12345678902",
                LocalDateTime.of(2026, 4, 15, 10, 0), "Prescription 2");
        Prescription third = createHeader("687065432109881", "12345678903",
                LocalDateTime.of(2026, 4, 15, 11, 0), "Prescription 3");
        third.setExpirationDate(null);

        Prescription createdFirst = service.createPrescription(first, List.of(createItem(1, 12, "matin")));
        Prescription createdSecond = service.createPrescription(second, List.of(createItem(5, 20, "soir")));
        Prescription createdThird = service.createPrescription(third, List.of(createItem(7, 30, "midi")));

        assertNotNull(createdFirst.getId());
        assertNotNull(createdSecond.getId());
        assertNotNull(createdThird.getId());
        assertEquals(3, List.of(createdFirst.getNumber(), createdSecond.getNumber(), createdThird.getNumber()).stream()
                .distinct().count());
        assertEquals(LocalDateTime.of(2026, 7, 15, 11, 0), createdThird.getExpirationDate());
        assertTrue(service.getPatientHistory("487065432109879").stream()
                .anyMatch(prescription -> createdFirst.getNumber().equals(prescription.getNumber())));
        assertTrue(service.getPatientHistory("587065432109880").stream()
                .anyMatch(prescription -> createdSecond.getNumber().equals(prescription.getNumber())));
        assertTrue(service.getPatientHistory("687065432109881").stream()
                .anyMatch(prescription -> createdThird.getNumber().equals(prescription.getNumber())));
    }

    private Prescription createHeader(String patientSsn, String doctorRpps, LocalDateTime issueDate, String comment) {
        Prescription prescription = new Prescription();
        prescription.setPatientSsn(patientSsn);
        prescription.setDoctorRpps(doctorRpps);
        prescription.setIssueDate(issueDate);
        prescription.setExpirationDate(issueDate.plusMonths(3));
        prescription.setStatus(PrescriptionStatus.ACTIVE);
        prescription.setGlobalComment(comment);
        return prescription;
    }

    private PrescriptionItem createItem(int medicineId, int prescribedQuantity, String instructions) {
        PrescriptionItem item = new PrescriptionItem();
        item.setMedicineId(medicineId);
        item.setDosageInstructions(instructions);
        item.setFrequency("1 fois par jour");
        item.setDuration("10 jours");
        item.setPrescribedQuantity(prescribedQuantity);
        item.setDispensedQuantity(0);
        item.setSpecificComment("Service item");
        return item;
    }
}
