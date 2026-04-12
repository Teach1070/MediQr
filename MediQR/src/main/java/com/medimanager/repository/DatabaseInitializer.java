package com.medimanager.repository;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Utility class for initializing the SQLite database.
 * 
 * This class creates the database schema and loads test data
 * automatically when the application starts for the first time.
 * 
 * @author Adem
 * @version 1.0
 */
public class DatabaseInitializer {
    
    /**
     * Checks if the database is already initialized.
     * 
     * @return true if tables exist, false otherwise
     */
    public static boolean isDatabaseInitialized() {
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                 "SELECT name FROM sqlite_master WHERE type='table' AND name='patient'")) {
            
            return rs.next();
            
        } catch (SQLException e) {
            System.err.println("Error checking database status: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Initializes the database with schema and test data.
     * Only runs if the database is not already initialized.
     */
    public static void initializeDatabase() {
        if (isDatabaseInitialized()) {
            System.out.println("Database already initialized.");
            return;
        }
        
        System.out.println("Initializing database for the first time...");
        
        try {
            // Execute schema creation
            try {
                executeSqlScript("mediqrdatabase.sql");
            } catch (Exception e) {
                // Try alternate location
                executeSqlScript("database/mediqrdatabase.sql");
            }
            System.out.println("Database schema created successfully!");
            
            // Execute test data
            try {
                executeSqlScript("02_data_test.sql");
            } catch (Exception e) {
                // Try alternate location
                executeSqlScript("database/02_data_test.sql");
            }
            System.out.println("Test data loaded successfully!");
            
            System.out.println("Database initialization complete!");
            System.out.println("You can now login with:");
            System.out.println("  Doctor: p.moreau@medecin.fr / password123");
            System.out.println("  Pharmacist: p.roux@pharmacie.fr / password123");
            
        } catch (Exception e) {
            System.err.println("Error initializing database: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Executes a SQL script from the resources folder.
     * 
     * @param scriptName name of the SQL file in resources
     * @throws Exception if execution fails
     */
    private static void executeSqlScript(String scriptName) throws Exception {
        // Load SQL script from resources
        InputStream is = DatabaseInitializer.class.getClassLoader()
                .getResourceAsStream(scriptName);
        
        if (is == null) {
            // Try with database/ prefix (for development)
            is = DatabaseInitializer.class.getClassLoader()
                    .getResourceAsStream("database/" + scriptName);
        }
        
        // Also try from file system (for development)
        if (is == null) {
            java.io.File file = new java.io.File("database/" + scriptName);
            if (file.exists()) {
                is = new java.io.FileInputStream(file);
            }
        }
        
        if (is == null) {
            throw new RuntimeException("SQL script not found: " + scriptName + 
                " (searched in: resources root, resources/database/, ./database/)");
        }
        
        // Execute script statement by statement while preserving trigger blocks.
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
             Connection conn = DatabaseConnection.getInstance().getConnection();
             Statement stmt = conn.createStatement()) {

            StringBuilder currentStatement = new StringBuilder();
            String line;
            boolean insideTrigger = false;

            while ((line = reader.readLine()) != null) {
                String trimmedLine = line.trim();

                if (trimmedLine.isEmpty() || trimmedLine.startsWith("--")) {
                    continue;
                }

                if (!insideTrigger && trimmedLine.toUpperCase().startsWith("CREATE TRIGGER")) {
                    insideTrigger = true;
                }

                currentStatement.append(line).append('\n');

                if (!insideTrigger && trimmedLine.endsWith(";")) {
                    executeStatement(stmt, currentStatement.toString());
                    currentStatement.setLength(0);
                } else if (insideTrigger && "END;".equalsIgnoreCase(trimmedLine)) {
                    executeStatement(stmt, currentStatement.toString());
                    currentStatement.setLength(0);
                    insideTrigger = false;
                }
            }

            if (!currentStatement.toString().trim().isEmpty()) {
                executeStatement(stmt, currentStatement.toString());
            }
        }
    }

    private static void executeStatement(Statement stmt, String sql) {
        String trimmed = sql.trim();
        if (trimmed.endsWith(";")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1).trim();
        }

        if (trimmed.isEmpty()) {
            return;
        }

        try {
            stmt.execute(trimmed);
        } catch (SQLException e) {
            if (!e.getMessage().contains("already exists")) {
                System.err.println("Error executing: " + trimmed.substring(0, Math.min(50, trimmed.length())) + "...");
                System.err.println("  " + e.getMessage());
            }
        }
    }
    
    /**
     * Resets the database (drops all tables and recreates).
     * WARNING: This will delete all data!
     */
    public static void resetDatabase() {
        System.out.println("Resetting database...");
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Drop all tables
            stmt.execute("DROP TABLE IF EXISTS dispensation_item");
            stmt.execute("DROP TABLE IF EXISTS dispensation");
            stmt.execute("DROP TABLE IF EXISTS prescription_item");
            stmt.execute("DROP TABLE IF EXISTS prescription");
            stmt.execute("DROP TABLE IF EXISTS medicine");
            stmt.execute("DROP TABLE IF EXISTS pharmacist");
            stmt.execute("DROP TABLE IF EXISTS doctor");
            stmt.execute("DROP TABLE IF EXISTS patient");
            stmt.execute("DROP TABLE IF EXISTS audit_log");
            
            System.out.println("All tables dropped. Reinitializing...");
            
            // Reinitialize
            initializeDatabase();
            
        } catch (SQLException e) {
            System.err.println("Error resetting database: " + e.getMessage());
        }
    }
}
