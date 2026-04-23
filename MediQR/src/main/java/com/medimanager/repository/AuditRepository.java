package com.medimanager.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class AuditRepository {

    private final Connection connection;

    public AuditRepository() {
        try {
            this.connection = DatabaseConnection.getInstance().getConnection();
        } catch (SQLException e) {
            throw new RuntimeException("Cannot initialize AuditRepository", e);
        }
    }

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
}
