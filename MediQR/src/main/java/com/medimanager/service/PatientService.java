package com.medimanager.service;

import com.medimanager.model.Patient;
import com.medimanager.repository.PatientRepository;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.logging.Logger;

/**
 * Service class for managing Patient business logic.
 * 
 * This class acts as an intermediary between the Controller and Repository layers.
 * It handles validation, business rules, and data processing before passing
 * to the repository. This is the layer that Elias will interact with.
 * 
 * @author Adem
 * @version 1.0
 * @see PatientRepository
 */
public class PatientService {

    private static final Logger LOGGER = Logger.getLogger(PatientService.class.getName());

    // Regex patterns for validation
    private static final Pattern SSN_PATTERN = Pattern.compile("^[0-9]{15}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^(0[1-9])(?:[ \\.]?[0-9]{2}){4}$");
    
    private final PatientRepository patientRepository;
    private final AuditService auditService;
    
    /**
     * Constructor - initializes the repository and audit service.
     */
    public PatientService() {
        this(new PatientRepository(), new AuditService());
    }
    
    /**
     * Constructor with dependency injection, used for testing.
     * 
     * @param patientRepository the patient repository
     * @param auditService the audit service for logging patient actions
     */
    PatientService(PatientRepository patientRepository, AuditService auditService) {
        this.patientRepository = patientRepository;
        this.auditService = auditService;
    }
    
    /**
     * Gets a patient by their Social Security Number.
     * This method is used by Elias when creating prescriptions!
     * 
     * @param ssn the Social Security Number
     * @return the Patient if found, null otherwise
     */
    public Patient getPatientBySSN(String ssn) {
        try {
            // Clean the SSN (remove spaces)
            String cleanSSN = cleanSSN(ssn);
            
            // Validate format first
            if (!isValidSSN(cleanSSN)) {
                LOGGER.warning("Invalid SSN format: " + ssn);
                return null;
            }
            
            return patientRepository.findBySSN(cleanSSN);
            
        } catch (SQLException e) {
            LOGGER.severe("Error fetching patient: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Checks if a patient exists in the database.
     * THIS IS THE CRITICAL METHOD ELIAS NEEDS!
     * Call this before creating a prescription.
     * 
     * @param ssn the Social Security Number to check
     * @return true if patient exists, false otherwise
     */
    public boolean patientExists(String ssn) {
        try {
            String cleanSSN = cleanSSN(ssn);
            
            if (!isValidSSN(cleanSSN)) {
                return false;
            }
            
            return patientRepository.exists(cleanSSN);
            
        } catch (Exception e) {
            LOGGER.severe("Error checking patient existence: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Creates a new patient after validating all data.
     * 
     * @param patient the Patient to create
     * @return List of validation errors (empty if successful)
     */
    public List<String> createPatient(Patient patient) {
        List<String> errors = validatePatient(patient);
        
        if (!errors.isEmpty()) {
            return errors; // Return validation errors
        }
        
        try {
            // Clean SSN before saving
            patient.setSocialSecurityNumber(cleanSSN(patient.getSocialSecurityNumber()));
            
            // Check if patient already exists
            if (patientRepository.exists(patient.getSocialSecurityNumber())) {
                errors.add("A patient with this SSN already exists");
                return errors;
            }
            
            boolean success = patientRepository.save(patient);
            
            if (success) {
                auditService.logPatientCreated(getCurrentUserId(), patient);
            } else {
                errors.add("Failed to save patient to database");
            }
            
        } catch (SQLException e) {
            errors.add("Database error: " + e.getMessage());
        }
        
        return errors;
    }
    
    /**
     * Updates an existing patient after validation.
     * 
     * @param patient the Patient with updated data
     * @return List of validation errors (empty if successful)
     */
    public List<String> updatePatient(Patient patient) {
        List<String> errors = validatePatient(patient);
        
        if (!errors.isEmpty()) {
            return errors;
        }
        
        try {
            // Check if patient exists
            if (!patientRepository.exists(patient.getSocialSecurityNumber())) {
                errors.add("Patient not found");
                return errors;
            }
            
            boolean success = patientRepository.update(patient);
            
            if (success) {
                auditService.logPatientUpdated(getCurrentUserId(), patient);
            } else {
                errors.add("Failed to update patient");
            }
            
        } catch (SQLException e) {
            errors.add("Database error: " + e.getMessage());
        }
        
        return errors;
    }
    
    /**
     * Deletes a patient from the database.
     * Note: Cannot delete if patient has prescriptions (FK constraint).
     * 
     * @param ssn the Social Security Number of patient to delete
     * @return true if deleted successfully, false otherwise
     */
    public boolean deletePatient(String ssn) {
        try {
            String cleanSSN = cleanSSN(ssn);
            
            if (!isValidSSN(cleanSSN)) {
                return false;
            }
            
            boolean deleted = patientRepository.delete(cleanSSN);
            if (deleted) {
                auditService.logPatientDeleted(getCurrentUserId(), cleanSSN);
            }
            return deleted;
            
        } catch (SQLException e) {
            if (e.getMessage().contains("foreign key")) {
                LOGGER.warning("Cannot delete: patient has prescriptions");
            }
            return false;
        }
    }
    
    /**
     * Gets all patients from the database.
     * 
     * @return List of all patients (empty list if error)
     */
    public List<Patient> getAllPatients() {
        try {
            return patientRepository.findAll();
        } catch (SQLException e) {
            LOGGER.severe("Error fetching patients: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    
    /**
     * Searches patients by name (first or last name).
     * 
     * @param query the search term
     * @return List of matching patients
     */
    public List<Patient> searchPatients(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAllPatients();
        }
        
        try {
            return patientRepository.searchByName(query.trim());
        } catch (SQLException e) {
            LOGGER.severe("Error searching patients: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    
    /**
     * Validates a patient's data.
     * Checks all required fields and formats.
     * 
     * @param patient the Patient to validate
     * @return List of validation error messages (empty if valid)
     */
    public List<String> validatePatient(Patient patient) {
        List<String> errors = new ArrayList<>();
        
        // Check null
        if (patient == null) {
            errors.add("Patient data is null");
            return errors;
        }
        
        // Validate SSN
        String ssn = patient.getSocialSecurityNumber();
        if (ssn == null || ssn.trim().isEmpty()) {
            errors.add("Social Security Number is required");
        } else if (!isValidSSN(cleanSSN(ssn))) {
            errors.add("SSN must be exactly 15 digits (French format)");
        }
        
        // Validate last name
        if (patient.getLastName() == null || patient.getLastName().trim().isEmpty()) {
            errors.add("Last name is required");
        } else if (patient.getLastName().trim().length() < 2) {
            errors.add("Last name must be at least 2 characters");
        }
        
        // Validate first name
        if (patient.getFirstName() == null || patient.getFirstName().trim().isEmpty()) {
            errors.add("First name is required");
        } else if (patient.getFirstName().trim().length() < 2) {
            errors.add("First name must be at least 2 characters");
        }
        
        // Validate birth date
        if (patient.getBirthDate() == null) {
            errors.add("Birth date is required");
        } else if (patient.getBirthDate().isAfter(LocalDate.now())) {
            errors.add("Birth date cannot be in the future");
        } else if (patient.getBirthDate().isBefore(LocalDate.now().minusYears(150))) {
            errors.add("Birth date seems invalid (more than 150 years ago)");
        }
        
        // Validate email (if provided)
        if (patient.getEmail() != null && !patient.getEmail().trim().isEmpty()) {
            if (!isValidEmail(patient.getEmail())) {
                errors.add("Email format is invalid");
            }
        }
        
        // Validate phone (if provided)
        if (patient.getPhone() != null && !patient.getPhone().trim().isEmpty()) {
            if (!isValidPhone(patient.getPhone())) {
                errors.add("Phone format is invalid (expected: 0X XX XX XX XX)");
            }
        }
        
        return errors;
    }
    
    /**
     * Validates SSN format (French Social Security Number).
     * Must be exactly 15 digits.
     * 
     * @param ssn the SSN to validate
     * @return true if valid
     */
    public boolean isValidSSN(String ssn) {
        if (ssn == null) return false;
        return SSN_PATTERN.matcher(ssn).matches();
    }
    
    /**
     * Validates email format.
     * 
     * @param email the email to validate
     * @return true if valid
     */
    public boolean isValidEmail(String email) {
        if (email == null) return false;
        return EMAIL_PATTERN.matcher(email).matches();
    }
    
    /**
     * Validates French phone number format.
     * Accepts formats: 0612345678, 06 12 34 56 78, 06.12.34.56.78
     * 
     * @param phone the phone number to validate
     * @return true if valid
     */
    public boolean isValidPhone(String phone) {
        if (phone == null) return false;
        return PHONE_PATTERN.matcher(phone).matches();
    }
    
    /**
     * Cleans SSN by removing all spaces.
     * French SSNs are sometimes written with spaces for readability.
     * 
     * @param ssn the SSN with possible spaces
     * @return clean SSN without spaces
     */
    /**
     * Returns the identifier of the currently authenticated user.
     * <p>
     * TODO: Replace with real session management once login is implemented.
     * 
     * @return the current user id, or "SYSTEM" if no user is logged in
     */
    private String getCurrentUserId() {
        return SessionManager.getInstance().getCurrentUserId() != null
                ? SessionManager.getInstance().getCurrentUserId()
                : "SYSTEM";
    }

    private String cleanSSN(String ssn) {
        if (ssn == null) return null;
        return ssn.replaceAll("\\s+", "");
    }
}
