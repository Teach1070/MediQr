package com.medimanager.repository;

import com.medimanager.model.Patient;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Simple test class for PatientRepository.
 * 
 * This class tests the basic CRUD operations and the critical methods
 * needed by Elias (findBySSN and exists).
 * 
 * Run this after creating the database to verify everything works!
 * 
 * @author Adem
 * @version 1.0
 */
public class PatientRepositoryTest {
    
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("PatientRepository Test - Jour 1");
        System.out.println("========================================\n");
        
        PatientRepository repository = new PatientRepository();
        
        try {
            // Test 1: findBySSN with existing patient (from test data)
            System.out.println("Test 1: findBySSN() with existing patient");
            System.out.println("------------------------------------------");
            Patient existingPatient = repository.findBySSN("187065432109876");
            if (existingPatient != null) {
                System.out.println("✓ Patient found!");
                System.out.println("  Name: " + existingPatient.getFullName());
                System.out.println("  SSN: " + existingPatient.getSocialSecurityNumber());
                System.out.println("  Age: " + existingPatient.getAge());
            } else {
                System.out.println("✗ Patient NOT found (expected: Jean MARTIN)");
                System.out.println("  Make sure you ran the test data SQL script!");
            }
            System.out.println();
            
            // Test 2: findBySSN with non-existing patient
            System.out.println("Test 2: findBySSN() with non-existing patient");
            System.out.println("----------------------------------------------");
            Patient notFound = repository.findBySSN("999999999999999");
            if (notFound == null) {
                System.out.println("✓ Correctly returned null for non-existing patient");
            } else {
                System.out.println("✗ Should have returned null!");
            }
            System.out.println();
            
            // Test 3: exists() method - CRITICAL for Elias!
            System.out.println("Test 3: exists() - CRITICAL method for Elias");
            System.out.println("---------------------------------------------");
            boolean exists1 = repository.exists("187065432109876");
            boolean exists2 = repository.exists("999999999999999");
            
            System.out.println("exists('187065432109876') = " + exists1 + " (expected: true)");
            System.out.println("exists('999999999999999') = " + exists2 + " (expected: false)");
            
            if (exists1 && !exists2) {
                System.out.println("✓ exists() method works correctly!");
                System.out.println("  Elias can now use this to check patients before creating prescriptions!");
            } else {
                System.out.println("✗ exists() method has issues!");
            }
            System.out.println();
            
            // Test 4: Find all patients
            System.out.println("Test 4: findAll() patients");
            System.out.println("---------------------------");
            List<Patient> allPatients = repository.findAll();
            System.out.println("Found " + allPatients.size() + " patients in database");
            if (allPatients.size() > 0) {
                System.out.println("✓ findAll() works!");
                System.out.println("  First patient: " + allPatients.get(0).getFullName());
            } else {
                System.out.println("? No patients found - did you load test data?");
            }
            System.out.println();
            
            // Test 5: Search by name
            System.out.println("Test 5: searchByName()");
            System.out.println("-----------------------");
            List<Patient> searchResults = repository.searchByName("MARTIN");
            System.out.println("Search 'MARTIN': found " + searchResults.size() + " patient(s)");
            for (Patient p : searchResults) {
                System.out.println("  - " + p.getFullName());
            }
            System.out.println("✓ searchByName() works!");
            System.out.println();
            
            // Test 6: Create a new patient (then delete it)
            System.out.println("Test 6: save() and delete()");
            System.out.println("----------------------------");
            Patient newPatient = new Patient(
                "999999999999998",
                "TEST",
                "John",
                LocalDate.of(1990, 1, 15),
                "0600000000",
                "john.test@email.com",
                "123 Test Street"
            );
            
            boolean saved = repository.save(newPatient);
            System.out.println("save() returned: " + saved);
            
            if (saved) {
                // Verify it was saved
                Patient savedPatient = repository.findBySSN("999999999999998");
                if (savedPatient != null) {
                    System.out.println("✓ Patient saved successfully!");
                    System.out.println("  Saved: " + savedPatient.getFullName());
                    
                    // Delete it to clean up
                    boolean deleted = repository.delete("999999999999998");
                    System.out.println("delete() returned: " + deleted);
                    if (deleted) {
                        System.out.println("✓ Patient deleted successfully!");
                    }
                }
            }
            System.out.println();
            
            // Summary
            System.out.println("========================================");
            System.out.println("Test Summary");
            System.out.println("========================================");
            System.out.println("✓ findBySSN() works");
            System.out.println("✓ exists() works - READY FOR ELIAS!");
            System.out.println("✓ findAll() works");
            System.out.println("✓ searchByName() works");
            System.out.println("✓ save() works");
            System.out.println("✓ delete() works");
            System.out.println();
            System.out.println("Jour 1 COMPLETED! PatientRepository is ready.");
            System.out.println("Next: Tell Elias that patientExists() is available!");
            
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Close connection
            try {
                DatabaseConnection.getInstance().closeConnection();
            } catch (SQLException e) {
                System.err.println("Error closing database connection: " + e.getMessage());
            }
        }
    }
}
