package com.medimanager.repository;

import com.medimanager.model.Patient;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * Repository class for Patient entity.
 * 
 * This class handles all database operations related to patients,
 * including CRUD operations and search functionality.
 * It uses the Repository pattern to abstract database access.
 * 
 * @author Adem
 * @version 1.0
 * @see Patient
 */
public class PatientRepository {

    private static final Logger LOGGER = Logger.getLogger(PatientRepository.class.getName());

    private Connection connection;
    
    /**
     * Constructs a PatientRepository and gets the database connection.
     * Uses the singleton DatabaseConnection to ensure single connection instance.
     */
    public PatientRepository() {
        try {
            this.connection = DatabaseConnection.getInstance().getConnection();
        } catch (SQLException e) {
            LOGGER.severe("Failed to get database connection: " + e.getMessage());
            throw new RuntimeException("Cannot initialize PatientRepository", e);
        }
    }
    
    /**
     * Finds a patient by their Social Security Number (SSN).
     * This method is used by Elias to check patient existence before creating prescriptions.
     * 
     * @param ssn the Social Security Number (15 digits)
     * @return the Patient object if found, null otherwise
     * @throws SQLException if database query fails
     */
    public Patient findBySSN(String ssn) throws SQLException {
        // Remove spaces if any (users might input with spaces)
        String cleanSSN = ssn.replaceAll("\\s+", "");
        
        String sql = "SELECT * FROM patient WHERE social_security_number = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, cleanSSN);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    // Map ResultSet to Patient object
                    return mapResultSetToPatient(rs);
                }
            }
        }
        
        return null; // Patient not found
    }
    
    /**
     * Checks if a patient exists in the database.
     * This is the critical method that Elias needs!
     * 
     * @param ssn the Social Security Number to check
     * @return true if patient exists, false otherwise
     */
    public boolean exists(String ssn) {
        try {
            Patient patient = findBySSN(ssn);
            return patient != null;
        } catch (SQLException e) {
            LOGGER.severe("Error checking patient existence: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Saves a new patient to the database.
     * 
     * @param patient the Patient object to save
     * @return true if saved successfully, false otherwise
     * @throws SQLException if insert fails
     */
    public boolean save(Patient patient) throws SQLException {
        String sql = "INSERT INTO patient (social_security_number, last_name, first_name, " +
                     "birth_date, phone, email, address) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, patient.getSocialSecurityNumber());
            stmt.setString(2, patient.getLastName());
            stmt.setString(3, patient.getFirstName());
            stmt.setString(4, patient.getBirthDate().toString());
            stmt.setString(5, patient.getPhone());
            stmt.setString(6, patient.getEmail());
            stmt.setString(7, patient.getAddress());
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }
    
    /**
     * Updates an existing patient in the database.
     * 
     * @param patient the Patient object with updated values
     * @return true if updated successfully, false otherwise
     * @throws SQLException if update fails
     */
    public boolean update(Patient patient) throws SQLException {
        String sql = "UPDATE patient SET last_name = ?, first_name = ?, birth_date = ?, " +
                     "phone = ?, email = ?, address = ? WHERE social_security_number = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, patient.getLastName());
            stmt.setString(2, patient.getFirstName());
            stmt.setString(3, patient.getBirthDate().toString());
            stmt.setString(4, patient.getPhone());
            stmt.setString(5, patient.getEmail());
            stmt.setString(6, patient.getAddress());
            stmt.setString(7, patient.getSocialSecurityNumber());
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }
    
    /**
     * Deletes a patient from the database.
     * Note: Cannot delete if patient has prescriptions (foreign key constraint).
     * 
     * @param ssn the Social Security Number of patient to delete
     * @return true if deleted successfully, false otherwise
     * @throws SQLException if delete fails
     */
    public boolean delete(String ssn) throws SQLException {
        String sql = "DELETE FROM patient WHERE social_security_number = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, ssn);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }
    
    /**
     * Gets all patients from the database.
     * 
     * @return List of all patients
     * @throws SQLException if query fails
     */
    public List<Patient> findAll() throws SQLException {
        List<Patient> patients = new ArrayList<>();
        String sql = "SELECT * FROM patient ORDER BY last_name, first_name";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                patients.add(mapResultSetToPatient(rs));
            }
        }
        
        return patients;
    }
    
    /**
     * Searches patients by name (first or last name).
     * 
     * @param query the search query
     * @return List of matching patients
     * @throws SQLException if query fails
     */
    public List<Patient> searchByName(String query) throws SQLException {
        List<Patient> patients = new ArrayList<>();
        String sql = "SELECT * FROM patient WHERE last_name LIKE ? OR first_name LIKE ? " +
                     "ORDER BY last_name, first_name";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            String searchPattern = "%" + query + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    patients.add(mapResultSetToPatient(rs));
                }
            }
        }
        
        return patients;
    }
    
    /**
     * Helper method to map a ResultSet row to a Patient object.
     * Centralizes the mapping logic to avoid duplication.
     * 
     * @param rs the ResultSet from a query
     * @return a populated Patient object
     * @throws SQLException if reading failsque
     */
    private Patient mapResultSetToPatient(ResultSet rs) throws SQLException {
        Patient patient = new Patient();
        
        patient.setSocialSecurityNumber(rs.getString("social_security_number"));
        patient.setLastName(rs.getString("last_name"));
        patient.setFirstName(rs.getString("first_name"));
        String birthDateStr = rs.getString("birth_date");
        if (birthDateStr != null && !birthDateStr.isEmpty()) {
            try {
                patient.setBirthDate(java.time.LocalDate.parse(birthDateStr));
            } catch (java.time.format.DateTimeParseException e) {
                // SQLite sometimes stores dates as timestamps when using setDate()
                try {
                    long ts = Long.parseLong(birthDateStr);
                    patient.setBirthDate(java.time.Instant.ofEpochMilli(ts)
                            .atZone(java.time.ZoneId.systemDefault())
                            .toLocalDate());
                } catch (NumberFormatException ex) {
                    patient.setBirthDate(null);
                }
            }
        } else {
            patient.setBirthDate(null);
        }
        patient.setPhone(rs.getString("phone"));
        patient.setEmail(rs.getString("email"));
        patient.setAddress(rs.getString("address"));
        
        return patient;
    }
}
