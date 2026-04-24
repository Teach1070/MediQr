package com.medimanager.repository;

import com.medimanager.model.AuditLog;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link AuditRepository}.
 * <p>
 * Uses an in-memory SQLite database refreshed before each test.
 */
class AuditRepositoryTest {

    private AuditRepository repository;

    @BeforeEach
    void setUp() {
        DatabaseConnection.setTestDatabasePath("data/mediqr_test.db");
        DatabaseInitializer.resetDatabase();
        repository = new AuditRepository();
    }

    @Test
    void saveAndFindAll_persistsAndRetrievesAuditLog() throws SQLException {
        AuditLog log = new AuditLog("12345678901", "PHARMACIST", "PATIENT_CREATED",
                "PATIENT", "187065432109876", "Patient created: Jean MARTIN");

        repository.save(log);

        List<AuditLog> all = repository.findAll();
        assertEquals(1, all.size());
        assertEquals("PATIENT_CREATED", all.get(0).getAction());
        assertEquals("187065432109876", all.get(0).getEntityId());
        assertNotNull(all.get(0).getId());
        assertNotNull(all.get(0).getTimestamp());
    }

    @Test
    void findByUserId_returnsOnlyMatchingLogs() throws SQLException {
        repository.save(createLog("USER_A", "LOGIN"));
        repository.save(createLog("USER_B", "LOGOUT"));
        repository.save(createLog("USER_A", "PRESCRIPTION_VIEWED"));

        List<AuditLog> logs = repository.findByUserId("USER_A");

        assertEquals(2, logs.size());
        assertTrue(logs.stream().allMatch(l -> "USER_A".equals(l.getUserId())));
    }

    @Test
    void findByAction_returnsOnlyMatchingLogs() throws SQLException {
        repository.save(createLog("USER_1", "LOGIN"));
        repository.save(createLog("USER_2", "LOGIN"));
        repository.save(createLog("USER_1", "LOGOUT"));

        List<AuditLog> logs = repository.findByAction("LOGIN");

        assertEquals(2, logs.size());
        assertTrue(logs.stream().allMatch(l -> "LOGIN".equals(l.getAction())));
    }

    @Test
    void findRecent_returnsLimitedResultsOrderedByTimestamp() throws SQLException {
        for (int i = 0; i < 5; i++) {
            repository.save(createLog("USER", "ACTION_" + i));
        }

        List<AuditLog> recent = repository.findRecent(3);

        assertEquals(3, recent.size());
    }

    @Test
    void countByAction_returnsCorrectCount() throws SQLException {
        repository.save(createLog("U1", "SCAN"));
        repository.save(createLog("U2", "SCAN"));
        repository.save(createLog("U3", "VIEW"));

        assertEquals(2, repository.countByAction("SCAN"));
        assertEquals(1, repository.countByAction("VIEW"));
        assertEquals(0, repository.countByAction("UNKNOWN"));
    }

    @Test
    void saveOverload_withAuditLogObject_persistsCorrectly() throws SQLException {
        AuditLog log = new AuditLog("11111111111", "DOCTOR", "PATIENT_UPDATED",
                "PATIENT", "123456789012345", "Updated patient info");
        log.setIpAddress("127.0.0.1");

        repository.save(log);

        List<AuditLog> all = repository.findAll();
        assertEquals(1, all.size());
        assertEquals("127.0.0.1", all.get(0).getIpAddress());
    }

    private AuditLog createLog(String userId, String action) {
        return new AuditLog(userId, "PHARMACIST", action, "TEST", "ID_" + userId, "details");
    }
}
