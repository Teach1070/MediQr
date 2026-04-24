package com.medimanager.repository;

import com.medimanager.model.AuditLog;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository for managing audit log entries in the database.
 * <p>
 * Follows the Repository pattern to isolate data access logic.
 *
 * @author Adem
 * @version 1.0
 */
public class AuditRepository {

    private final Connection connection;

    /**
     * Default constructor that obtains a connection from the singleton
     * {@link DatabaseConnection}.
     */
    public AuditRepository() {
        try {
            this.connection = DatabaseConnection.getInstance().getConnection();
        } catch (SQLException e) {
            throw new RuntimeException("Cannot initialize AuditRepository", e);
        }
    }

    /**
     * Package-private constructor used for testing with a specific connection.
     *
     * @param connection the database connection to use
     */
    AuditRepository(Connection connection) {
        this.connection = connection;
    }

    /**
     * Persists a generic audit log entry.
     *
     * @param userId     the user who performed the action
     * @param userType   the type of user (e.g. PHARMACIST, DOCTOR, SYSTEM)
     * @param action     the action code (e.g. PATIENT_CREATED, LOGIN)
     * @param entityType the affected entity type (e.g. PATIENT, PRESCRIPTION)
     * @param entityId   the identifier of the affected entity
     * @param details    additional textual details
     * @throws SQLException if a database error occurs
     */
    public void save(String userId,
                     String userType,
                     String action,
                     String entityType,
                     String entityId,
                     String details) throws SQLException {
        String sql = "INSERT INTO audit_log (user_id, user_type, action, entity_type, entity_id, details) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, userId);
            stmt.setString(2, userType);
            stmt.setString(3, action);
            stmt.setString(4, entityType);
            stmt.setString(5, entityId);
            stmt.setString(6, details);
            stmt.executeUpdate();
        }
    }

    /**
     * Persists an {@link AuditLog} object.
     *
     * @param auditLog the audit log entry to save
     * @throws SQLException if a database error occurs
     */
    public void save(AuditLog auditLog) throws SQLException {
        String sql = "INSERT INTO audit_log (user_id, user_type, action, entity_type, entity_id, details, ip_address) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, auditLog.getUserId());
            stmt.setString(2, auditLog.getUserType());
            stmt.setString(3, auditLog.getAction());
            stmt.setString(4, auditLog.getEntityType());
            stmt.setString(5, auditLog.getEntityId());
            stmt.setString(6, auditLog.getDetails());
            stmt.setString(7, auditLog.getIpAddress());
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    auditLog.setId(rs.getLong(1));
                }
            }
        }
    }

    /**
     * Retrieves all audit log entries ordered by most recent first.
     *
     * @return list of all audit logs
     * @throws SQLException if a database error occurs
     */
    public List<AuditLog> findAll() throws SQLException {
        String sql = "SELECT id, timestamp, user_id, user_type, action, entity_type, entity_id, details, ip_address " +
                "FROM audit_log ORDER BY timestamp DESC";
        List<AuditLog> logs = new ArrayList<>();

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                logs.add(mapRow(rs));
            }
        }
        return logs;
    }

    /**
     * Retrieves audit logs for a specific user.
     *
     * @param userId the user identifier
     * @return list of matching audit logs
     * @throws SQLException if a database error occurs
     */
    public List<AuditLog> findByUserId(String userId) throws SQLException {
        String sql = "SELECT id, timestamp, user_id, user_type, action, entity_type, entity_id, details, ip_address " +
                "FROM audit_log WHERE user_id = ? ORDER BY timestamp DESC";
        List<AuditLog> logs = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    logs.add(mapRow(rs));
                }
            }
        }
        return logs;
    }

    /**
     * Retrieves audit logs for a specific action type.
     *
     * @param action the action code
     * @return list of matching audit logs
     * @throws SQLException if a database error occurs
     */
    public List<AuditLog> findByAction(String action) throws SQLException {
        String sql = "SELECT id, timestamp, user_id, user_type, action, entity_type, entity_id, details, ip_address " +
                "FROM audit_log WHERE action = ? ORDER BY timestamp DESC";
        List<AuditLog> logs = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, action);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    logs.add(mapRow(rs));
                }
            }
        }
        return logs;
    }

    /**
     * Retrieves the most recent audit log entries.
     *
     * @param limit maximum number of entries to retrieve
     * @return list of recent audit logs
     * @throws SQLException if a database error occurs
     */
    public List<AuditLog> findRecent(int limit) throws SQLException {
        String sql = "SELECT id, timestamp, user_id, user_type, action, entity_type, entity_id, details, ip_address " +
                "FROM audit_log ORDER BY timestamp DESC LIMIT ?";
        List<AuditLog> logs = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, limit);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    logs.add(mapRow(rs));
                }
            }
        }
        return logs;
    }

    /**
     * Counts the number of audit entries for a given action.
     *
     * @param action the action code
     * @return the number of matching entries
     * @throws SQLException if a database error occurs
     */
    public int countByAction(String action) throws SQLException {
        String sql = "SELECT COUNT(*) FROM audit_log WHERE action = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, action);
            try (ResultSet rs = stmt.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private AuditLog mapRow(ResultSet rs) throws SQLException {
        AuditLog log = new AuditLog();
        log.setId(rs.getLong("id"));
        log.setTimestamp(rs.getTimestamp("timestamp") != null
                ? rs.getTimestamp("timestamp").toLocalDateTime()
                : null);
        log.setUserId(rs.getString("user_id"));
        log.setUserType(rs.getString("user_type"));
        log.setAction(rs.getString("action"));
        log.setEntityType(rs.getString("entity_type"));
        log.setEntityId(rs.getString("entity_id"));
        log.setDetails(rs.getString("details"));
        log.setIpAddress(rs.getString("ip_address"));
        return log;
    }
}
