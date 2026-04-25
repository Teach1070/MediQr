package com.medimanager;

import com.medimanager.repository.DatabaseInitializer;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * JavaFX entry point for the MediQR application.
 * Opens the patient management view.
 *
 * @author Adem
 * @version 1.0
 */
public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Initialize the database before loading the UI
        DatabaseInitializer.initializeDatabase();
        System.out.println("Database path: " + java.nio.file.Paths.get("data/mediqr.db").toAbsolutePath());

        // Ensure database connection is closed on shutdown
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                com.medimanager.repository.DatabaseConnection.getInstance().closeConnection();
            } catch (Exception e) {
                System.err.println("Error closing database: " + e.getMessage());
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
