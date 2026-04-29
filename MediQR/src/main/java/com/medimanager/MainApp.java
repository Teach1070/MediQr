package com.medimanager;

import com.medimanager.repository.DatabaseInitializer;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.logging.FileHandler;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/**
 * JavaFX entry point for the MediQR application.
 * Opens the patient management view.
 *
 * @author Adem
 * @version 1.0
 */
public class MainApp extends Application {

    private static final Logger LOGGER = Logger.getLogger(MainApp.class.getName());

    /**
     * Configures logging to write to both console and a file.
     */
    private static void configureLogging() {
        try {
            // Create logs directory if it doesn't exist
            if (!Files.exists(Paths.get("logs"))) {
                Files.createDirectory(Paths.get("logs"));
            }

            FileHandler fileHandler = new FileHandler("logs/mediqr.log", true);
            fileHandler.setFormatter(new SimpleFormatter());
            Logger.getLogger("").addHandler(fileHandler);
        } catch (IOException e) {
            LOGGER.warning("Could not configure file logging: " + e.getMessage());
        }
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Configure logging first
        configureLogging();

        // Initialize the database before loading the UI
        DatabaseInitializer.initializeDatabase();
        LOGGER.info("Database path: " + java.nio.file.Paths.get("data/mediqr.db").toAbsolutePath());

        // Ensure database connection is closed on shutdown
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                com.medimanager.repository.DatabaseConnection.getInstance().closeConnection();
            } catch (Exception e) {
                LOGGER.severe("Error closing database: " + e.getMessage());
            }
        }));

        // Load the login view
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/LoginView.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root);
        primaryStage.setTitle("MediQR - Connexion");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(400);
        primaryStage.setMinHeight(400);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
