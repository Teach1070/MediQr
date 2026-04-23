package com.medimanager.controller;

import com.medimanager.model.Alert;
import com.medimanager.model.Prescription;
import com.medimanager.model.ValidationResult;
import com.medimanager.service.PrescriptionService;
import com.medimanager.service.PrescriptionValidator;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.Optional;

public class PharmacistController {

    @FXML
    private TextField pharmacistRppsField;

    @FXML
    private TextField prescriptionNumberField;

    @FXML
    private Label validationStatusLabel;

    @FXML
    private Label patientLabel;

    @FXML
    private Label doctorLabel;

    @FXML
    private Label prescriptionStateLabel;

    @FXML
    private ListView<Alert> alertsListView;

    private final PrescriptionService prescriptionService = new PrescriptionService();
    private final PrescriptionValidator prescriptionValidator = new PrescriptionValidator();

    private Prescription currentPrescription;
    private ValidationResult currentValidationResult;

    @FXML
    public void initialize() {
        pharmacistRppsField.setText("98765432101");
        alertsListView.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(Alert item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                    return;
                }
                setText("[" + item.getSeverity() + "] " + item.getMessage());
                setStyle(item.getSeverity().name().equals("CRITICAL")
                        ? "-fx-text-fill: #b71c1c; -fx-font-weight: bold;"
                        : "-fx-text-fill: #e65100;");
            }
        });
        resetView();
    }

    @FXML
    private void handleValidate() {
        String prescriptionNumber = prescriptionNumberField.getText() == null
                ? ""
                : prescriptionNumberField.getText().trim();

        if (prescriptionNumber.isEmpty()) {
            showError("Validation", "Veuillez saisir un numero de prescription.");
            return;
        }

        currentPrescription = prescriptionService.getPrescriptionByNumber(prescriptionNumber);
        if (currentPrescription == null) {
            resetView();
            showError("Prescription introuvable", "Aucune prescription ne correspond a ce numero.");
            return;
        }

        currentValidationResult = prescriptionValidator.validateForDispensation(currentPrescription);
        refreshSummary();

        if (currentValidationResult.hasAlerts()) {
            showAlertsPopup();
        } else {
            showInfo("Validation", "Aucune alerte detectee. La prescription peut etre traitee.");
        }
    }

    @FXML
    private void handleClear() {
        prescriptionNumberField.clear();
        resetView();
    }

    private void refreshSummary() {
        if (currentPrescription == null || currentValidationResult == null) {
            resetView();
            return;
        }

        patientLabel.setText(currentPrescription.getPatientSsn());
        doctorLabel.setText(currentPrescription.getDoctorRpps());
        prescriptionStateLabel.setText(currentPrescription.getStatus() == null
                ? "-"
                : currentPrescription.getStatus().name());
        alertsListView.setItems(FXCollections.observableArrayList(currentValidationResult.getAlerts()));

        if (currentValidationResult.hasAlerts()) {
            validationStatusLabel.setText(currentValidationResult.isAcceptedDespiteAlerts()
                    ? "Acceptee avec justification"
                    : "Alertes detectees");
        } else {
            validationStatusLabel.setText("Valide");
        }
    }

    private void resetView() {
        currentPrescription = null;
        currentValidationResult = null;
        validationStatusLabel.setText("-");
        patientLabel.setText("-");
        doctorLabel.setText("-");
        prescriptionStateLabel.setText("-");
        alertsListView.setItems(FXCollections.emptyObservableList());
    }

    private void showAlertsPopup() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Alertes pharmacien");
        dialog.setHeaderText("Des alertes ont ete detectees pour cette prescription.");

        ButtonType rejectButton = new ButtonType("Refuser", ButtonBar.ButtonData.CANCEL_CLOSE);
        ButtonType acceptButton = new ButtonType("Accepter malgre les alertes", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(rejectButton, acceptButton);

        ListView<Alert> popupAlerts = new ListView<>(FXCollections.observableArrayList(currentValidationResult.getAlerts()));
        popupAlerts.setPrefHeight(180);
        popupAlerts.setCellFactory(alertsListView.getCellFactory());

        TextArea justificationArea = new TextArea();
        justificationArea.setPromptText("Justification obligatoire si vous acceptez malgre les alertes.");
        justificationArea.setWrapText(true);
        justificationArea.setPrefRowCount(4);

        VBox content = new VBox(10,
                new Label("Prescription : " + currentPrescription.getNumber()),
                popupAlerts,
                new Label("Justification"),
                justificationArea
        );
        dialog.getDialogPane().setContent(content);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isEmpty()) {
            return;
        }

        String pharmacistRpps = pharmacistRppsField.getText() == null
                ? null
                : pharmacistRppsField.getText().trim();

        if (result.get() == acceptButton) {
            try {
                prescriptionValidator.acceptDespiteAlerts(
                        currentValidationResult,
                        pharmacistRpps,
                        justificationArea.getText()
                );
                refreshSummary();
                showInfo("Validation", "La validation a ete acceptee et la justification a ete enregistree.");
            } catch (IllegalArgumentException e) {
                showError("Justification requise", e.getMessage());
                showAlertsPopup();
            }
        } else {
            prescriptionValidator.rejectDispensation(
                    currentValidationResult,
                    pharmacistRpps,
                    justificationArea.getText()
            );
            refreshSummary();
            showInfo("Validation", "La dispensation a ete refusee et le refus a ete journalise.");
        }
    }

    private void showInfo(String title, String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String title, String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
