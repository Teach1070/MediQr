package com.medimanager.controller;

import com.medimanager.model.Patient;
import com.medimanager.service.PatientService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Controller for the patient lookup view.
 * <p>
 * Allows patients to access their own prescriptions by entering
 * their social security number (NISS), without requiring a password.
 *
 * @author Adem
 * @version 1.0
 */
public class PatientLookupController {

    @FXML
    private TextField ssnField;

    @FXML
    private Button lookupButton;

    @FXML
    private Button backButton;

    @FXML
    private Label errorLabel;

    private final PatientService patientService = new PatientService();

    @FXML
    public void initialize() {
        lookupButton.setOnAction(event -> handleLookup());
        backButton.setOnAction(event -> openLoginView());
        errorLabel.setVisible(false);
    }

    private void handleLookup() {
        String ssn = ssnField.getText();

        errorLabel.setVisible(false);
        errorLabel.setText(" ");

        if (ssn == null || ssn.isBlank()) {
            showError("Veuillez saisir votre numéro de sécurité sociale.");
            return;
        }

        String cleanSsn = ssn.trim().replaceAll("\\s", "");
        if (!cleanSsn.matches("\\d{15}")) {
            showError("Le numéro doit contenir exactement 15 chiffres.");
            return;
        }

        Patient patient = patientService.getPatientBySSN(cleanSsn);
        if (patient == null) {
            showError("Aucun patient trouvé avec ce numéro.");
            return;
        }

        openPatientPrescriptions(patient);
    }

    private void openPatientPrescriptions(Patient patient) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/PatientPrescriptionsView.fxml"));
            Parent root = loader.load();

            PatientPrescriptionsController controller = loader.getController();
            controller.setPatient(patient);

            Stage stage = (Stage) lookupButton.getScene().getWindow();
            if (stage != null) {
                Scene scene = new Scene(root);
                stage.setTitle("MediQR - Mes ordonnances");
                stage.setScene(scene);
                stage.setMinWidth(900);
                stage.setMinHeight(600);
                stage.centerOnScreen();
            }
        } catch (Exception e) {
            showError("Impossible d'ouvrir vos ordonnances : " + e.getMessage());
        }
    }

    private void openLoginView() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/LoginView.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) backButton.getScene().getWindow();
            if (stage != null) {
                Scene scene = new Scene(root);
                stage.setTitle("MediQR - Connexion");
                stage.setScene(scene);
                stage.centerOnScreen();
            }
        } catch (Exception e) {
            showError("Impossible de retourner à la connexion : " + e.getMessage());
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }
}
