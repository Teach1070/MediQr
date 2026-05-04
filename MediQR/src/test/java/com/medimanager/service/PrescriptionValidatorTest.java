package com.medimanager.service;

import com.medimanager.model.ValidationResult;
import com.medimanager.repository.DatabaseConnection;
import com.medimanager.repository.DatabaseInitializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PrescriptionValidatorTest {

    private PrescriptionValidator validator;
    private PrescriptionService prescriptionService;

    @BeforeEach
    void setUp() {
        DatabaseConnection.setTestDatabasePath("data/mediqr_test.db");
        DatabaseInitializer.resetDatabase();
        validator = new PrescriptionValidator();
        prescriptionService = new PrescriptionService();
    }

    @Test
    void validateForDispensation_returnsNoAlertForValidPrescription() {
        ValidationResult result = validator.validateForDispensation("RX-2026-000001");

        assertFalse(result.hasAlerts());
    }

    @Test
    void validateForDispensation_detectsExpiredPrescription() {
        ValidationResult result = validator.validateForDispensation("RX-2026-000005");

        assertTrue(result.hasAlerts());
        assertTrue(result.getAlerts().stream().anyMatch(alert -> "PRESCRIPTION_EXPIRED".equals(alert.getCode())));
    }

    @Test
    void validateForDispensation_detectsAlreadyDispensedPrescription() {
        ValidationResult result = validator.validateForDispensation("RX-2026-000010");

        assertTrue(result.getAlerts().stream().anyMatch(alert -> "PRESCRIPTION_ALREADY_DISPENSED".equals(alert.getCode())));
    }

    @Test
    void validateForDispensation_detectsInactiveDoctor() {
        var prescription = prescriptionService.getPrescriptionByNumber("RX-2026-000001");
        prescription.setDoctorRpps("12345678905");

        ValidationResult result = validator.validateForDispensation(prescription);

        assertTrue(result.getAlerts().stream().anyMatch(alert -> "DOCTOR_INACTIVE".equals(alert.getCode())));
    }

    @Test
    void acceptDespiteAlerts_requiresJustificationAndWritesAuditLog() throws Exception {
        ValidationResult result = validator.validateForDispensation("RX-2026-000005");

        assertThrows(IllegalArgumentException.class,
                () -> validator.acceptDespiteAlerts(result, "98765432101", " "));

        validator.acceptDespiteAlerts(result, "98765432101", "Ordonnance confirmee manuellement");

        assertTrue(result.isAcceptedDespiteAlerts());
        assertEquals("Ordonnance confirmee manuellement", result.getOverrideJustification());

        // Wait for asynchronous audit write to complete
        Thread.sleep(300);
        assertEquals(1, countAuditEntries("VALIDATION_OVERRIDE"));
    }

    @Test
    void rejectDispensation_persistsRejectionAndWritesAuditLog() throws Exception {
        var prescription = prescriptionService.getPrescriptionByNumber("RX-2026-000001");
        ValidationResult result = new ValidationResult(prescription);

        validator.rejectDispensation(result, "98765432101", "Motif de test");

        // Verify persistence in prescription_rejection table
        assertTrue(countRejectionEntries(prescription.getId()) >= 1);

        // Wait for asynchronous audit write to complete
        Thread.sleep(300);
        assertTrue(countAuditEntries("VALIDATION_REJECTED") >= 1);
    }

    @Test
    void validateForDispensation_detectsPreviouslyRejectedPrescription() {
        // First, reject the prescription
        var prescription = prescriptionService.getPrescriptionByNumber("RX-2026-000001");
        ValidationResult resultReject = new ValidationResult(prescription);
        validator.rejectDispensation(resultReject, "98765432101", "Test refus precedent");

        // Then validate again — should detect the previous rejection
        ValidationResult result = validator.validateForDispensation("RX-2026-000001");

        assertTrue(result.hasAlerts());
        assertTrue(result.getAlerts().stream()
                .anyMatch(alert -> "PRESCRIPTION_REFUSED".equals(alert.getCode())));
    }

    private int countAuditEntries(String action) throws Exception {
        Connection connection = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = connection.prepareStatement(
                "SELECT COUNT(*) FROM audit_log WHERE action = ?")) {
            stmt.setString(1, action);
            try (ResultSet rs = stmt.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private int countRejectionEntries(int prescriptionId) throws Exception {
        Connection connection = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = connection.prepareStatement(
                "SELECT COUNT(*) FROM prescription_rejection WHERE prescription_id = ?")) {
            stmt.setInt(1, prescriptionId);
            try (ResultSet rs = stmt.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}
