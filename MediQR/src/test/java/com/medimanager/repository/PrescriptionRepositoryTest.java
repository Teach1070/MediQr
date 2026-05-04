package com.medimanager.repository;

import com.medimanager.model.Prescription;
import com.medimanager.model.PrescriptionStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PrescriptionRepositoryTest {

    private PrescriptionRepository repository;

    @BeforeEach
    void setUp() {
        DatabaseConnection.setTestDatabasePath("data/mediqr_test.db");
        DatabaseInitializer.resetDatabase();
        repository = new PrescriptionRepository();
    }

    @Test
    void findByNumber_returnsExistingPrescription() throws SQLException {
        Prescription prescription = repository.findByNumber("RX-2026-000001");

        assertNotNull(prescription);
        assertEquals("RX-2026-000001", prescription.getNumber());
        assertEquals("187065432109876", prescription.getPatientSsn());
        assertEquals("12345678901", prescription.getDoctorRpps());
    }

    @Test
    void findByPatientSSN_returnsPatientHistory() throws SQLException {
        List<Prescription> prescriptions = repository.findByPatientSSN("187065432109876");

        assertEquals(2, prescriptions.size());
        assertTrue(prescriptions.stream().anyMatch(p -> "RX-2026-000001".equals(p.getNumber())));
        assertTrue(prescriptions.stream().anyMatch(p -> "RX-2026-000005".equals(p.getNumber())));
    }

    @Test
    void findByDoctorRpps_returnsDoctorPrescriptions() throws SQLException {
        List<Prescription> prescriptions = repository.findByDoctorRpps("12345678901");

        assertEquals(4, prescriptions.size());
        assertTrue(prescriptions.stream().anyMatch(p -> "RX-2026-000001".equals(p.getNumber())));
        assertTrue(prescriptions.stream().anyMatch(p -> "RX-2026-000010".equals(p.getNumber())));
    }

    @Test
    void isAlreadyDispensed_returnsTrueOnlyForDispensedPrescription() throws SQLException {
        assertTrue(repository.isAlreadyDispensed("RX-2026-000010"));
        assertFalse(repository.isAlreadyDispensed("RX-2026-000001"));
        assertFalse(repository.isAlreadyDispensed("RX-9999-UNKNOWN"));
    }

    @Test
    void saveAndUpdate_persistPrescription() throws SQLException {
        Prescription prescription = new Prescription();
        prescription.setNumber("TEST-RX-REPO-001");
        prescription.setPatientSsn("187065432109876");
        prescription.setDoctorRpps("12345678901");
        prescription.setIssueDate(LocalDateTime.of(2026, 4, 12, 10, 0));
        prescription.setExpirationDate(LocalDateTime.of(2026, 7, 12, 10, 0));
        prescription.setStatus(PrescriptionStatus.ACTIVE);
        prescription.setGlobalComment("Repository test");
        prescription.setQrCodeData("TEST|RX|001");

        Prescription saved = repository.save(prescription);

        assertNotNull(saved.getId());

        Prescription found = repository.findByNumber("TEST-RX-REPO-001");
        assertNotNull(found);
        assertEquals("Repository test", found.getGlobalComment());

        found.setStatus(PrescriptionStatus.CANCELLED);
        found.setGlobalComment("Repository test updated");

        assertTrue(repository.update(found));

        Prescription updated = repository.findByNumber("TEST-RX-REPO-001");
        assertNotNull(updated);
        assertEquals(PrescriptionStatus.CANCELLED, updated.getStatus());
        assertEquals("Repository test updated", updated.getGlobalComment());
    }

    @Test
    void isRejected_returnsFalseWhenNoRejection() throws SQLException {
        assertFalse(repository.isRejected(1));
    }

    @Test
    void rejectPrescription_persistsRejectionAndIsRejectedReturnsTrue() throws SQLException {
        assertFalse(repository.isRejected(1));

        repository.rejectPrescription(1, "98765432101", "Test de refus");

        assertTrue(repository.isRejected(1));
    }
}
