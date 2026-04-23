package com.medimanager.repository;

import com.medimanager.model.Doctor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DoctorRepository {

    private final Connection connection;

    public DoctorRepository() {
        try {
            this.connection = DatabaseConnection.getInstance().getConnection();
        } catch (SQLException e) {
            throw new RuntimeException("Cannot initialize DoctorRepository", e);
        }
    }

    public List<Doctor> findAllActive() throws SQLException {
        String sql = "SELECT * FROM doctor WHERE active = 1 ORDER BY last_name, first_name";
        List<Doctor> doctors = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                doctors.add(mapRow(rs));
            }
        }

        return doctors;
    }

    public Doctor findByRpps(String rpps) throws SQLException {
        String sql = "SELECT * FROM doctor WHERE rpps = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, rpps);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    private Doctor mapRow(ResultSet rs) throws SQLException {
        Doctor doctor = new Doctor();
        doctor.setRpps(rs.getString("rpps"));
        doctor.setLastName(rs.getString("last_name"));
        doctor.setFirstName(rs.getString("first_name"));
        doctor.setSpecialty(rs.getString("specialty"));
        doctor.setPhone(rs.getString("phone"));
        doctor.setEmail(rs.getString("email"));
        doctor.setActive(rs.getInt("active") == 1);
        String inactivationReason = rs.getString("inactivation_reason");
        if (inactivationReason != null && !inactivationReason.isBlank()) {
            doctor.setInactivationReason(com.medimanager.model.InactivationReason.valueOf(inactivationReason));
        }
        return doctor;
    }
}
