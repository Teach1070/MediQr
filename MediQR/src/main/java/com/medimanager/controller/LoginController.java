package com.medimanager.controller;

import com.medimanager.model.User;
import com.medimanager.model.UserRole;
import com.medimanager.service.AuthService;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Controller for the login view.
 *
 * Handles user authentication and navigation to the appropriate view
 * based on the authenticated user's role.
 *
 * @author Adem
 * @version 1.0
 */
public class LoginController {

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Button loginButton;

    @FXML
    private Label errorLabel;

    @FXML
    private Button patientButton;

    private final AuthService authService = new AuthService();

    /**
     * Initializes the controller.
     */
    @FXML
    public void initialize() {
        loginButton.setOnAction(event -> handleLogin());
        patientButton.setOnAction(event -> openPatientLookup());
        errorLabel.setVisible(false);
    }

    /**
     * Handles the login button click.
     * Authenticates asynchronously and redirects on success.
     */
    private void handleLogin() {
        String email = emailField.getText();
        String password = passwordField.getText();

        errorLabel.setVisible(false);
        errorLabel.setText(" ");

        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            showError("Veuillez saisir votre email et votre mot de passe.");
            return;
        }

        setLoading(true);

        Task<User> task = new Task<>() {
            @Override
            protected User call() {
                return authService.login(email.trim(), password);
            }
        };

        task.setOnSucceeded(event -> {
            setLoading(false);
            User user = task.getValue();
            if (user != null) {
                navigateByRole(user.getRole());
            }
        });

        task.setOnFailed(event -> {
            setLoading(false);
            Throwable ex = task.getException();
            String message = ex != null && ex.getMessage() != null
                    ? ex.getMessage()
                    : "Erreur de connexion";
            showError(message);
        });

        new Thread(task).start();
    }

    /**
     * Navigates to the appropriate view based on the user's role.
     *
     * @param role the authenticated user's role
     */
    private void navigateByRole(UserRole role) {
        String fxmlPath = switch (role) {
            case DOCTOR -> "/PatientView.fxml";
            case PHARMACIST -> "/ScanView.fxml";
            case ADMIN, PATIENT -> "/PatientView.fxml"; // Fallback for now
        };

        String title = switch (role) {
            case DOCTOR -> "MediQR - Espace Médecin";
            case PHARMACIST -> "MediQR - Espace Pharmacien";
            case ADMIN -> "MediQR - Espace Admin";
            case PATIENT -> "MediQR - Espace Patient";
        };

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            Stage stage = (Stage) loginButton.getScene().getWindow();
            if (stage != null) {
                Scene scene = new Scene(root);
                stage.setTitle(title);
                stage.setScene(scene);
                stage.centerOnScreen();
            }
        } catch (Exception e) {
            showError("Impossible d'ouvrir l'application : " + e.getMessage());
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }

    private void openPatientLookup() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/PatientLookupView.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) patientButton.getScene().getWindow();
            if (stage != null) {
                Scene scene = new Scene(root);
                stage.setTitle("MediQR - Accès patient");
                stage.setScene(scene);
                stage.setMinWidth(400);
                stage.setMinHeight(400);
                stage.centerOnScreen();
            }
        } catch (Exception e) {
            showError("Impossible d'ouvrir l'accès patient : " + e.getMessage());
        }
    }

    private void setLoading(boolean loading) {
        loginButton.setDisable(loading);
        emailField.setDisable(loading);
        passwordField.setDisable(loading);
        patientButton.setDisable(loading);
    }
}
