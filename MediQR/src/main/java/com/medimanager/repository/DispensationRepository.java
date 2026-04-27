package com.medimanager.repository;

import com.medimanager.model.Dispensation;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;

public class DispensationRepository {

    private final Connection connection;

    public DispensationRepository() {
        try {
            this.connection = DatabaseConnection.getInstance().getConnection();
        } catch (SQLException e) {
            throw new RuntimeException("Cannot initialize DispensationRepository", e);
        }
    }

    public Dispensation save(Dispensation dispensation) throws SQLException {
        String sql = "INSERT INTO dispensation (prescription_id, pharmacist_rpps, dispensation_date, type, comment) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, dispensation.getPrescriptionId());
            stmt.setString(2, dispensation.getPharmacistRpps());
            stmt.setTimestamp(3, Timestamp.valueOf(dispensation.getDispensationDate()));
            stmt.setString(4, dispensation.getType().name());
            if (dispensation.getComment() == null) {
                stmt.setNull(5, Types.VARCHAR);
            } else {
                stmt.setString(5, dispensation.getComment());
            }
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    dispensation.setId(rs.getInt(1));
                }
            }
        }

        return dispensation;
    }
}
