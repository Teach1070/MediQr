package com.medimanager;

import com.medimanager.repository.DatabaseInitializer;
import com.medimanager.repository.PatientRepository;
import com.medimanager.model.Patient;

import java.util.List;

/**
 * Main entry point for the MediQR application.
 * 
 * This class initializes the database and tests the patient repository.
 * 
 * @author Adem
 * @version 1.0
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("==============================================");
        System.out.println("MediQR - Gestion des prescriptions médicales");
        System.out.println("==============================================\n");
        
        // Initialize the database (creates tables and test data if needed)
        System.out.println("Initializing database...");
        DatabaseInitializer.initializeDatabase();
        System.out.println();
        
        // Test the patient repository
        System.out.println("Testing PatientRepository...");
        testPatientRepository();
        
        System.out.println("\nApplication ready! Database created at: data/mediqr.db");
        System.out.println("You can now open it in DB Browser for SQLite.");
    }
    
    /**
     * Tests the patient repository to verify database is working.
     */
    private static void testPatientRepository() {
        PatientRepository repository = new PatientRepository();
        
        try {
            // Test 1: Check if test patients exist
            System.out.println("\n1. Checking test patients:");
            String[] testSSNs = {"187065432109876", "287065432109877", "387065432109878"};
            
            for (String ssn : testSSNs) {
                Patient p = repository.findBySSN(ssn);
                if (p != null) {
                    System.out.println("   ✓ " + p.getFullName() + " (SSN: " + ssn + ")");
                } else {
                    System.out.println("   ✗ Patient not found: " + ssn);
                }
            }
            
            // Test 2: List all patients
            System.out.println("\n2. Total patients in database:");
            List<Patient> allPatients = repository.findAll();
            System.out.println("   " + allPatients.size() + " patients found");
            
            // Test 3: Search
            System.out.println("\n3. Search for 'MARTIN':");
            List<Patient> searchResults = repository.searchByName("MARTIN");
            for (Patient p : searchResults) {
                System.out.println("   - " + p.getFullName());
            }
            
        } catch (Exception e) {
            System.err.println("Error testing repository: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
