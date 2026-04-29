package com.medimanager.repository;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;
import java.util.logging.Logger;

/**
 * Singleton class for managing SQLite database connections.
 * 
 * This class provides a single point of access to the local SQLite database.
 * The database is stored as a simple file in the project folder.
 * 
 * @author Adem
 * @version 1.0
 */
public class DatabaseConnection {

    private static final Logger LOGGER = Logger.getLogger(DatabaseConnection.class.getName());

    private static String DB_URL;
    private static String DB_PATH;
    
    // The single instance of this class
    private static DatabaseConnection instance;
    
    // The database connection
    private Connection connection;
    
    /**
     * Static block to load configuration from properties file.
     * This runs when the class is first loaded.
     */
    static {
        loadConfiguration();
    }
    
    /**
     * Loads database configuration from the properties file.
     * If the file is not found, uses default values.
     * For SQLite, the database is a local file.
     */
    private static void loadConfiguration() {
        Properties props = new Properties();
        
        // Try to load from properties file
        try (InputStream input = DatabaseConnection.class.getClassLoader()
                .getResourceAsStream("database.properties")) {
            
            if (input != null) {
                props.load(input);
                LOGGER.info("Configuration loaded from database.properties");
            } else {
                LOGGER.warning("database.properties not found, using default configuration");
            }
            
        } catch (IOException e) {
            LOGGER.severe("Error loading configuration: " + e.getMessage());
        }
        
        // Set database file path (default: data/mediqr.db in project folder)
        DB_PATH = props.getProperty("database.path", "data/mediqr.db");
        DB_URL = "jdbc:sqlite:" + DB_PATH;
    }
    
    /**
     * Private constructor to prevent instantiation from outside.
     * Loads the SQLite driver and establishes the connection.
     * Creates the database file and folder if they don't exist.
     * 
     * @throws SQLException if connection fails
     */
    private DatabaseConnection() throws SQLException {
        try {
            // Create data directory if it doesn't exist
            Path dataDir = Paths.get(DB_PATH).getParent();
            if (dataDir != null && !Files.exists(dataDir)) {
                Files.createDirectories(dataDir);
                LOGGER.info("Created data directory: " + dataDir.toAbsolutePath());
            }
            
            // Load the SQLite JDBC driver
            Class.forName("org.sqlite.JDBC");
            
            // Create the connection
            this.connection = DriverManager.getConnection(DB_URL);
            
            // Enable foreign keys (SQLite disables them by default!)
            try (Statement stmt = connection.createStatement()) {
                stmt.execute("PRAGMA foreign_keys = ON");
            }
            
            LOGGER.info("Connected to SQLite database: " + DB_PATH);
            LOGGER.info("Database location: " + Paths.get(DB_PATH).toAbsolutePath());
            
        } catch (ClassNotFoundException e) {
            LOGGER.severe("SQLite JDBC Driver not found!");
            LOGGER.severe("Make sure you added sqlite-jdbc to your Maven dependencies.");
            throw new SQLException("Driver not found", e);
        } catch (IOException e) {
            LOGGER.severe("Error creating data directory: " + e.getMessage());
            throw new SQLException("Cannot create database directory", e);
        }
    }
    
    /**
     * Gets the single instance of DatabaseConnection.
     * Creates the instance if it doesn't exist yet.
     * 
     * @return the DatabaseConnection instance
     * @throws SQLException if connection fails
     */
    public static DatabaseConnection getInstance() throws SQLException {
        // Check if instance is null or connection is closed
        if (instance == null) {
            instance = new DatabaseConnection();
        } else {
            try {
                if (instance.getConnection().isClosed()) {
                    instance = new DatabaseConnection();
                }
            } catch (SQLException e) {
                instance = new DatabaseConnection();
            }
        }
        return instance;
    }
    
    /**
     * Returns the active database connection.
     * 
     * @return Connection object to the database
     */
    public Connection getConnection() {
        return this.connection;
    }
    
    /**
     * Closes the database connection.
     * Should be called when the application shuts down.
     */
    public void closeConnection() {
        if (this.connection != null) {
            try {
                this.connection.close();
                LOGGER.info("Database connection closed.");
            } catch (SQLException e) {
                LOGGER.severe("Error closing connection: " + e.getMessage());
            }
        }
    }
    
    /**
     * Quick method to test if database connection works.
     * Useful for debugging.
     * 
     * @return true if connection is successful, false otherwise
     */
    public static boolean testConnection() {
        try {
            Connection conn = getInstance().getConnection();
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            LOGGER.severe("Connection test failed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Returns the path to the database file.
     * Useful for showing user where data is stored.
     *
     * @return path to the database file
     */
    public static String getDatabasePath() {
        return DB_PATH;
    }

    /**
     * Sets a test database path and forces the singleton to be recreated.
     * Should only be used in tests to avoid destroying the main database.
     *
     * @param path path to the test database file
     */
    public static void setTestDatabasePath(String path) {
        DB_PATH = path;
        DB_URL = "jdbc:sqlite:" + DB_PATH;
        if (instance != null) {
            instance.closeConnection();
            instance = null;
        }
    }
    
    /**
     * Checks if the database file exists.
     * 
     * @return true if database file exists
     */
    public static boolean databaseExists() {
        return Files.exists(Paths.get(DB_PATH));
    }
}
