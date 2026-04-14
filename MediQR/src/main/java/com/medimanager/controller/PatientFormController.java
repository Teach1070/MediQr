package com.medimanager.controller;

import com.medimanager.model.Patient;
import com.medimanager.service.PatientService;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DatePicker;
import javafx.scene.control.DialogPane;
import javafx.scene.control.TextField;

import java.util.List;

/**
 * Controller for the patient form dialog.
 * Handles creation and edition of patients with real-time validation.
 *
 * @author Adem
 * @version 1.0
 */
public class PatientFormController {

    @FXML
    private DialogPane dialogPane;

    @FXML
    private ButtonType saveButtonType;

    @FXML
    private TextField ssnField;

    @FXML
    private TextField lastNameField;

    @FXML
    private TextField firstNameField;

    @FXML
    private DatePicker birthDatePicker;

    @FXML
    private TextField phoneField;

    @FXML
    private TextField emailField;

    @FXML
    private TextField addressField;

    private final PatientService patientService = new PatientService();
    private Patient patient;
    private boolean saveClicked = false;

    /**
     * Initializes the controller.
     * Sets up an event filter on the save button to validate before closing.
     */
    @FXML
    public void initialize() {
        if (saveButtonType != null) {
            javafx.scene.Node saveButton = dialogPane.lookupButton(saveButtonType);
            saveButton.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
                if (!validateAndSave()) {
                    event.consume(); // Prevent dialog from closing
                }
            });
        }
    }

    /**
     * Sets the patient to edit, or null for a new patient.
     *
     * @param patient the patient to edit, or null
     */
    public void setPatient(Patient patient) {
        this.patient = patient;
        if (patient != null) {
            ssnField.setText(patient.getSocialSecurityNumber());
            ssnField.setDisable(true); // SSN is the primary key and cannot be changed
            lastNameField.setText(patient.getLastName());
            firstNameField.setText(patient.getFirstName());
            birthDatePicker.setValue(patient.getBirthDate());
            phoneField.setText(patient.getPhone() != null ? patient.getPhone() : "");
            emailField.setText(patient.getEmail() != null ? patient.getEmail() : "");
            addressField.setText(patient.getAddress() != null ? patient.getAddress() : "");
        } else {
            ssnField.setText("");
            ssnField.setDisable(false);
            lastNameField.setText("");
            firstNameField.setText("");
            birthDatePicker.setValue(null);
            phoneField.setText("");
            emailField.setText("");
            addressField.setText("");
        }
    }

    /**
     * Validates the form and saves the patient.
     *
     * @return true if validation and save succeeded
     */
    private boolean validateAndSave() {
        Patient tempPatient = new Patient();
        tempPatient.setSocialSecurityNumber(ssnField.getText().trim());
        tempPatient.setLastName(lastNameField.getText().trim());
        tempPatient.setFirstName(firstNameField.getText().trim());
        tempPatient.setBirthDate(birthDatePicker.getValue());
        tempPatient.setPhone(phoneField.getText().trim().isEmpty() ? null : phoneField.getText().trim());
        tempPatient.setEmail(emailField.getText().trim().isEmpty() ? null : emailField.getText().trim());
        tempPatient.setAddress(addressField.getText().trim().isEmpty() ? null : addressField.getText().trim());

        List<String> errors;
        if (patient == null) {
            errors = patientService.createPatient(tempPatient);
        } else {
            // Keep original SSN for update
            tempPatient.setSocialSecurityNumber(patient.getSocialSecurityNumber());
            errors = patientService.updatePatient(tempPatient);
        }

        if (errors.isEmpty()) {
            saveClicked = true;
            if (patient != null) {
                // Update the existing patient object with new values
                patient.setLastName(tempPatient.getLastName());
                patient.setFirstName(tempPatient.getFirstName());
                patient.setBirthDate(tempPatient.getBirthDate());
                patient.setPhone(tempPatient.getPhone());
                patient.setEmail(tempPatient.getEmail());
                patient.setAddress(tempPatient.getAddress());
            }
            return true;
        } else {
            showAlert("Erreur de validation", String.join("\n", errors));
            return false;
        }
    }

    /**
     * @return true if the user clicked save and validation passed
     */
    public boolean isSaveClicked() {
        return saveClicked;
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
