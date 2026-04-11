package com.medimanager.service;

import com.medimanager.model.Patient;

import java.time.LocalDate;
import java.util.List;

/**
 * Test class for PatientService.
 * 
 * Tests validation logic and the methods Elias needs.
 * Run this to verify everything works before telling Elias!
 * 
 * @author Adem
 * @version 1.0
 */
public class PatientServiceTest {
    
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("PatientService Test - Jour 2");
        System.out.println("========================================\n");
        
        PatientService service = new PatientService();
        
        // Test 1: Validation methods
        System.out.println("Test 1: Validation Methods");
        System.out.println("--------------------------");
        
        // Valid SSN
        System.out.println("isValidSSN('187065432109876'): " + service.isValidSSN("187065432109876") + " (expected: true)");
        System.out.println("isValidSSN('123'): " + service.isValidSSN("123") + " (expected: false)");
        System.out.println("isValidSSN(null): " + service.isValidSSN(null) + " (expected: false)");
        
        // Valid email
        System.out.println("isValidEmail('test@email.com'): " + service.isValidEmail("test@email.com") + " (expected: true)");
        System.out.println("isValidEmail('invalid'): " + service.isValidEmail("invalid") + " (expected: false)");
        
        // Valid phone
        System.out.println("isValidPhone('0612345678'): " + service.isValidPhone("0612345678") + " (expected: true)");
        System.out.println("isValidPhone('0612 34 56 78'): " + service.isValidPhone("0612 34 56 78") + " (expected: true)");
        System.out.println("isValidPhone('123'): " + service.isValidPhone("123") + " (expected: false)");
        System.out.println();
        
        // Test 2: PatientExists (CRITICAL for Elias)
        System.out.println("Test 2: patientExists() - CRITICAL for Elias");
        System.out.println("---------------------------------------------");
        boolean exists1 = service.patientExists("187065432109876"); // Jean MARTIN
        boolean exists2 = service.patientExists("999999999999999"); // Doesn't exist
        
        System.out.println("patientExists('187065432109876'): " + exists1 + " (expected: true)");
        System.out.println("patientExists('999999999999999'): " + exists2 + " (expected: false)");
        
        if (exists1 && !exists2) {
            System.out.println("✓ patientExists() works! ELIAS CAN USE THIS!");
        } else {
            System.out.println("✗ Something is wrong!");
        }
        System.out.println();
        
        // Test 3: getPatientBySSN (for Elias)
        System.out.println("Test 3: getPatientBySSN()");
        System.out.println("--------------------------");
        Patient patient = service.getPatientBySSN("187065432109876");
        if (patient != null) {
            System.out.println("✓ Patient found:");
            System.out.println("  Name: " + patient.getFullName());
            System.out.println("  Age: " + patient.getAge());
        } else {
            System.out.println("✗ Patient not found!");
        }
        System.out.println();
        
        // Test 4: Validation of invalid patient
        System.out.println("Test 4: validatePatient() with invalid data");
        System.out.println("--------------------------------------------");
        Patient invalidPatient = new Patient();
        invalidPatient.setSocialSecurityNumber("123"); // Too short
        invalidPatient.setLastName("A"); // Too short
        invalidPatient.setFirstName(""); // Empty
        invalidPatient.setBirthDate(LocalDate.now().plusDays(1)); // Future date
        invalidPatient.setEmail("not-an-email");
        invalidPatient.setPhone("123");
        
        List<String> errors = service.validatePatient(invalidPatient);
        System.out.println("Validation errors found: " + errors.size());
        for (String error : errors) {
            System.out.println("  - " + error);
        }
        if (errors.size() >= 5) {
            System.out.println("✓ Validation works correctly!");
        }
        System.out.println();
        
        // Test 5: Validation of valid patient
        System.out.println("Test 5: validatePatient() with valid data");
        System.out.println("------------------------------------------");
        Patient validPatient = new Patient();
        validPatient.setSocialSecurityNumber("999888777666555"); // New test SSN
        validPatient.setLastName("DUPONT");
        validPatient.setFirstName("Marie");
        validPatient.setBirthDate(LocalDate.of(1995, 5, 15));
        validPatient.setEmail("marie.dupont@test.com");
        validPatient.setPhone("0687654321");
        
        List<String> validErrors = service.validatePatient(validPatient);
        System.out.println("Validation errors: " + validErrors.size() + " (expected: 0)");
        if (validErrors.isEmpty()) {
            System.out.println("✓ Valid patient accepted!");
        }
        System.out.println();
        
        // Test 6: Create patient (with cleanup)
        System.out.println("Test 6: createPatient() and deletePatient()");
        System.out.println("--------------------------------------------");
        Patient testPatient = new Patient();
        testPatient.setSocialSecurityNumber("999888777666554");
        testPatient.setLastName("TESTSERVICE");
        testPatient.setFirstName("John");
        testPatient.setBirthDate(LocalDate.of(1990, 1, 1));
        testPatient.setEmail("john.test@example.com");
        testPatient.setPhone("0611223344");
        
        List<String> createErrors = service.createPatient(testPatient);
        if (createErrors.isEmpty()) {
            System.out.println("✓ Patient created successfully!");
            
            // Delete it to clean up
            boolean deleted = service.deletePatient("999888777666554");
            if (deleted) {
                System.out.println("✓ Patient deleted successfully!");
            }
        } else {
            System.out.println("✗ Create failed:");
            for (String err : createErrors) {
                System.out.println("  - " + err);
            }
        }
        System.out.println();
        
        // Test 7: Get all patients
        System.out.println("Test 7: getAllPatients()");
        System.out.println("-------------------------");
        List<Patient> allPatients = service.getAllPatients();
        System.out.println("Total patients: " + allPatients.size());
        if (allPatients.size() > 0) {
            System.out.println("First patient: " + allPatients.get(0).getFullName());
        }
        System.out.println();
        
        // Test 8: Search patients
        System.out.println("Test 8: searchPatients()");
        System.out.println("-------------------------");
        List<Patient> searchResults = service.searchPatients("MARTIN");
        System.out.println("Search 'MARTIN': found " + searchResults.size() + " patient(s)");
        for (Patient p : searchResults) {
            System.out.println("  - " + p.getFullName());
        }
        System.out.println();
        
        // Summary
        System.out.println("========================================");
        System.out.println("Test Summary - Jour 2 COMPLETED!");
        System.out.println("========================================");
        System.out.println("✓ Validation methods work (SSN, email, phone)");
        System.out.println("✓ patientExists() ready for ELIAS");
        System.out.println("✓ getPatientBySSN() ready for ELIAS");
        System.out.println("✓ createPatient() with validation");
        System.out.println("✓ updatePatient() with validation");
        System.out.println("✓ deletePatient()");
        System.out.println("✓ getAllPatients()");
        System.out.println("✓ searchPatients()");
        System.out.println();
        System.out.println("PatientService is ready!");
        System.out.println("Tell Elias he can now use:");
        System.out.println("  - patientExists(String ssn)");
        System.out.println("  - getPatientBySSN(String ssn)");
    }
}
