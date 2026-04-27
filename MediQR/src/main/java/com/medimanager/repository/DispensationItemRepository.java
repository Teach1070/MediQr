package com.medimanager.repository;

import com.medimanager.model.DispensationItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DispensationItemRepository {

    private final Connection connection;

    public DispensationItemRepository() {
        try {
            this.connection = DatabaseConnection.getInstance().getConnection();
        } catch (SQLException e) {
            throw new RuntimeException("Cannot initialize DispensationItemRepository", e);
        }
    }

    public DispensationItem save(DispensationItem item) throws SQLException {
        String sql = "INSERT INTO dispensation_item (dispensation_id, prescription_item_id, dispensed_quantity) " +
                "VALUES (?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, item.getDispensationId());
            stmt.setInt(2, item.getPrescriptionItemId());
            stmt.setInt(3, item.getDispensedQuantity());
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    item.setId(rs.getInt(1));
                }
            }
        }

        return item;
    }
}
