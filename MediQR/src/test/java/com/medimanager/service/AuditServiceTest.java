package com.medimanager.service;

import com.medimanager.model.Alert;
import com.medimanager.model.AlertSeverity;
import com.medimanager.model.Patient;
import com.medimanager.model.Prescription;
import com.medimanager.model.ValidationResult;
import com.medimanager.repository.AuditRepository;
import com.medimanager.repository.DatabaseConnection;
import com.medimanager.repository.DatabaseInitializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link AuditService}.
 * <p>
 * Uses a synchronous executor to avoid flakiness caused by asynchronous writes.
 */
class AuditServiceTest {

    private AuditService auditService;
    private AuditRepository auditRepository;
    private ExecutorService syncExecutor;

    @BeforeEach
    void setUp() {
        DatabaseConnection.setTestDatabasePath("data/mediqr_test.db");
        DatabaseInitializer.resetDatabase();
        auditRepository = new AuditRepository();
        syncExecutor = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r);
            t.setDaemon(true);
            return t;
        });
        auditService = new AuditService(auditRepository, syncExecutor);
    }

    @Test
    void logPatientCreated_writesAuditEntry() throws Exception {
        Patient patient = new Patient();
        patient.setSocialSecurityNumber("123456789012345");
        patient.setLastName("DUPONT");
        patient.setFirstName("Marie");

        auditService.logPatientCreated("11111111111", patient);
        flushExecutor();

        assertEquals(1, countAuditEntries("PATIENT_CREATED"));
    }

    @Test
    void logPatientUpdated_writesAuditEntry() throws Exception {
        Patient patient = new Patient();
        patient.setSocialSecurityNumber("123456789012345");
        patient.setLastName("DURAND");
        patient.setFirstName("Pierre");

        auditService.logPatientUpdated("11111111111", patient);
        flushExecutor();

        assertEquals(1, countAuditEntries("PATIENT_UPDATED"));
    }

    @Test
    void logPatientDeleted_writesAuditEntry() throws Exception {
        auditService.logPatientDeleted("11111111111", "123456789012345");
        flushExecutor();

        assertEquals(1, countAuditEntries("PATIENT_DELETED"));
    }

    @Test
    void logPrescriptionViewed_writesAuditEntry() throws Exception {
        Prescription prescription = new Prescription();
        prescription.setId(42);
        prescription.setNumber("RX-2025-000042");

        auditService.logPrescriptionViewed("98765432101", prescription);
        flushExecutor();

        assertEquals(1, countAuditEntries("PRESCRIPTION_VIEWED"));
    }

    @Test
    void logLogin_writesAuditEntry() throws Exception {
        auditService.logLogin("11111111111", "DOCTOR");
        flushExecutor();

        assertEquals(1, countAuditEntries("LOGIN"));
    }

    @Test
    void logLogout_writesAuditEntry() throws Exception {
        auditService.logLogout("11111111111", "DOCTOR");
        flushExecutor();

        assertEquals(1, countAuditEntries("LOGOUT"));
    }

    @Test
    void logQrCodeScanned_success_writesAuditEntry() throws Exception {
        auditService.logQrCodeScanned("98765432101", "RX-2025-000042", true);
        flushExecutor();

        assertEquals(1, countAuditEntries("QR_SCANNED"));
    }

    @Test
    void logQrCodeScanned_nullPrescriptionNumber_isIgnored() throws Exception {
        auditService.logQrCodeScanned("98765432101", null, false);
        flushExecutor();

        assertEquals(0, countAuditEntries("QR_SCANNED"));
    }

    @Test
    void logPrescriptionValidationOverride_writesAuditEntry() throws Exception {
        Prescription prescription = new Prescription();
        prescription.setId(1);
        prescription.setNumber("RX-2025-000001");

        ValidationResult result = new ValidationResult(prescription);
        result.addAlert(new Alert("TEST_ALERT", AlertSeverity.WARNING, "Test"));

        auditService.logPrescriptionValidationOverride("98765432101", result, "Urgence");
        flushExecutor();

        assertEquals(1, countAuditEntries("VALIDATION_OVERRIDE"));
    }

    @Test
    void logPrescriptionValidationRejected_writesAuditEntry() throws Exception {
        Prescription prescription = new Prescription();
        prescription.setId(1);
        prescription.setNumber("RX-2025-000001");

        ValidationResult result = new ValidationResult(prescription);

        auditService.logPrescriptionValidationRejected("98765432101", result, "Faux medicament");
        flushExecutor();

        assertEquals(1, countAuditEntries("VALIDATION_REJECTED"));
    }

    @Test
    void logDispensationCreated_writesAuditEntry() throws Exception {
        Prescription prescription = new Prescription();
        prescription.setId(1);
        prescription.setNumber("RX-2025-000001");

        auditService.logDispensationCreated("98765432101", prescription, "Dispensation complete");
        flushExecutor();

        assertEquals(1, countAuditEntries("DISPENSATION_CREATED"));
    }

    @Test
    void auditLog_doesNotThrowWhenRepositoryFails() throws Exception {
        // Simulate a repository that always fails
        AuditRepository failingRepo = new AuditRepository() {
            @Override
            public void save(String userId, String userType, String action,
                             String entityType, String entityId, String details) {
                throw new RuntimeException("DB is down");
            }
        };
        AuditService resilientService = new AuditService(failingRepo, syncExecutor);

        assertDoesNotThrow(() -> {
            resilientService.logLogin("11111111111", "DOCTOR");
            flushExecutor();
        });
    }

    private void flushExecutor() throws InterruptedException {
        auditService.shutdown();
        syncExecutor.awaitTermination(2, TimeUnit.SECONDS);
        // Recreate for next test
        syncExecutor = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r);
            t.setDaemon(true);
            return t;
        });
        auditService = new AuditService(auditRepository, syncExecutor);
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

    @FunctionalInterface
    interface ThrowingRunnable {
        void run() throws Exception;
    }

    private static void assertDoesNotThrow(ThrowingRunnable runnable) {
        try {
            runnable.run();
        } catch (Exception e) {
            throw new AssertionError("Expected no exception but got: " + e.getMessage(), e);
        }
    }
}
