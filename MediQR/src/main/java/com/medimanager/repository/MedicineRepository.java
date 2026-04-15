package com.medimanager.repository;

import com.medimanager.model.Medicine;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MedicineRepository {

    private final Connection connection;

    public MedicineRepository() {
        try {
            this.connection = DatabaseConnection.getInstance().getConnection();
        } catch (SQLException e) {
            throw new RuntimeException("Cannot initialize MedicineRepository", e);
        }
    }

    public List<Medicine> findAllActive() throws SQLException {
        String sql = "SELECT * FROM medicine WHERE active = 1 ORDER BY name, form, dosage";
        List<Medicine> medicines = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                medicines.add(mapRow(rs));
            }
        }

        return medicines;
    }

    public Medicine findById(int id) throws SQLException {
        String sql = "SELECT * FROM medicine WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    private Medicine mapRow(ResultSet rs) throws SQLException {
        Medicine medicine = new Medicine();
        medicine.setId(rs.getInt("id"));
        medicine.setName(rs.getString("name"));
        medicine.setForm(rs.getString("form"));
        medicine.setDosage(rs.getString("dosage"));
        medicine.setActive(rs.getInt("active") == 1);
        return medicine;
    }
}
