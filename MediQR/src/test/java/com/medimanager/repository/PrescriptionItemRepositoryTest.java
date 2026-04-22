package com.medimanager.repository;

import com.medimanager.model.Prescription;
import com.medimanager.model.PrescriptionItem;
import com.medimanager.model.PrescriptionStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class   PrescriptionItemRepositoryTest {

    private PrescriptionRepository prescriptionRepository;
    private PrescriptionItemRepository itemRepository;

    @BeforeEach
    void setUp() {
        DatabaseConnection.setTestDatabasePath("data/mediqr_test.db");
        DatabaseInitializer.resetDatabase();
        prescriptionRepository = new PrescriptionRepository();
        itemRepository = new PrescriptionItemRepository();
    }

    @Test
    void findByPrescriptionId_returnsExistingItems() throws SQLException {
        Prescription prescription = prescriptionRepository.findByNumber("ORD-2026-000001");
        assertNotNull(prescription);

        List<PrescriptionItem> items = itemRepository.findByPrescriptionId(prescription.getId());

        assertEquals(2, items.size());
        assertEquals(prescription.getId(), items.get(0).getPrescriptionId());
    }

    @Test
    void saveAndUpdate_persistItemForPrescription() throws SQLException {
        Prescription prescription = new Prescription();
        prescription.setNumber("TEST-RX-ITEM-001");
        prescription.setPatientSsn("287065432109877");
        prescription.setDoctorRpps("12345678902");
        prescription.setIssueDate(LocalDateTime.of(2026, 4, 12, 11, 0));
        prescription.setExpirationDate(LocalDateTime.of(2026, 7, 12, 11, 0));
        prescription.setStatus(PrescriptionStatus.ACTIVE);
        prescription.setGlobalComment("Item repository test");
        prescription.setQrCodeData("TEST|ITEM|001");

        Prescription savedPrescription = prescriptionRepository.save(prescription);
        assertNotNull(savedPrescription.getId());

        PrescriptionItem item = new PrescriptionItem();
        item.setPrescriptionId(savedPrescription.getId());
        item.setMedicineId(1);
        item.setDosageInstructions("1 comprime matin");
        item.setFrequency("1 fois par jour");
        item.setDuration("7 jours");
        item.setPrescribedQuantity(7);
        item.setDispensedQuantity(0);
        item.setSpecificComment("Test line");

        PrescriptionItem savedItem = itemRepository.save(item);
        assertNotNull(savedItem.getId());

        List<PrescriptionItem> items = itemRepository.findByPrescriptionId(savedPrescription.getId());
        assertEquals(1, items.size());
        assertEquals("1 comprime matin", items.get(0).getDosageInstructions());

        PrescriptionItem storedItem = items.get(0);
        storedItem.setDispensedQuantity(3);
        storedItem.setSpecificComment("Updated line");

        assertTrue(itemRepository.update(storedItem));

        List<PrescriptionItem> updatedItems = itemRepository.findByPrescriptionId(savedPrescription.getId());
        assertEquals(1, updatedItems.size());
        assertEquals(3, updatedItems.get(0).getDispensedQuantity());
        assertEquals("Updated line", updatedItems.get(0).getSpecificComment());
        assertNotNull(itemRepository.findById(savedItem.getId()));
    }

    @Test
    void deleteByPrescriptionId_removesAllItemsForPrescription() throws SQLException {
        int prescriptionId = createPrescriptionWithTwoItems();

        List<PrescriptionItem> beforeDelete = itemRepository.findByPrescriptionId(prescriptionId);
        assertEquals(2, beforeDelete.size());

        int deletedRows = itemRepository.deleteByPrescriptionId(prescriptionId);
        assertEquals(2, deletedRows);

        List<PrescriptionItem> afterDelete = itemRepository.findByPrescriptionId(prescriptionId);
        assertTrue(afterDelete.isEmpty());
    }

    @Test
    void delete_removesSingleItem() throws SQLException {
        int prescriptionId = createPrescriptionWithTwoItems();
        List<PrescriptionItem> items = itemRepository.findByPrescriptionId(prescriptionId);

        assertEquals(2, items.size());
        assertTrue(itemRepository.delete(items.get(0).getId()));
        assertEquals(1, itemRepository.findByPrescriptionId(prescriptionId).size());
    }

    private int createPrescriptionWithTwoItems() throws SQLException {
        Prescription prescription = new Prescription();
        prescription.setNumber("TEST-RX-ITEM-DELETE-" + System.nanoTime());
        prescription.setPatientSsn("387065432109878");
        prescription.setDoctorRpps("12345678901");
        prescription.setIssueDate(LocalDateTime.of(2026, 4, 12, 12, 0));
        prescription.setExpirationDate(LocalDateTime.of(2026, 7, 12, 12, 0));
        prescription.setStatus(PrescriptionStatus.ACTIVE);
        prescription.setGlobalComment("Delete test");
        prescription.setQrCodeData("TEST|DELETE");

        int prescriptionId = prescriptionRepository.save(prescription).getId();

        insertItem(prescriptionId, 1, "Morning", 5);
        insertItem(prescriptionId, 2, "Evening", 8);

        return prescriptionId;
    }

    private void insertItem(int prescriptionId, int medicineId, String instructions, int quantity) throws SQLException {
        PrescriptionItem item = new PrescriptionItem();
        item.setPrescriptionId(prescriptionId);
        item.setMedicineId(medicineId);
        item.setDosageInstructions(instructions);
        item.setFrequency("1 fois par jour");
        item.setDuration("5 jours");
        item.setPrescribedQuantity(quantity);
        item.setDispensedQuantity(0);
        itemRepository.save(item);
    }
}
