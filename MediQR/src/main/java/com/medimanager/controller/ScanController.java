package com.medimanager.controller;

import com.medimanager.model.Prescription;
import com.medimanager.service.PrescriptionService;
import com.medimanager.service.QRCodeService;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;

import java.io.File;

/**
 * Controller for the QR code scanning view.
 *
 * Supports two scanning modes:
 * 1. Manual input or barcode scanner (USB handheld scanner acts as a keyboard)
 * 2. Load a QR code image from a file
 *
 * The USB scanner (D5100Y 2D) sends the scanned text followed by an Enter key,
 * which triggers the TextField's onAction event.
 */
public class ScanController {

    @FXML
    private ImageView previewImageView;

    @FXML
    private TextField scanInputField;

    @FXML
    private Button loadFileButton;

    @FXML
    private Button clearButton;

    @FXML
    private Label resultLabel;

    @FXML
    private TextArea resultDetails;

    private final QRCodeService qrCodeService = new QRCodeService();
    private final PrescriptionService prescriptionService = new PrescriptionService();

    @FXML
    public void initialize() {
        setupEventHandlers();
        // Focus the scan field so the scanner input goes directly there
        javafx.application.Platform.runLater(() -> scanInputField.requestFocus());
    }

    private void setupEventHandlers() {
        loadFileButton.setOnAction(event -> handleLoadFromFile());
        clearButton.setOnAction(event -> handleClear());

        // The scanner sends text + Enter, which triggers onAction
        scanInputField.setOnAction(event -> handleScanInput());
    }

    /**
     * Handles text received from the barcode scanner.
     * The scanner acts as a keyboard and sends an Enter at the end.
     */
    private void handleScanInput() {
        String qrData = scanInputField.getText().trim();
        scanInputField.clear();

        if (qrData.isEmpty()) {
            return;
        }

        // If it looks like raw QR data (starts with our prefix), process it directly
        if (qrData.startsWith("MEDIQR")) {
            processDecodedData(qrData);
        } else {
            resultLabel.setText("Format inconnu");
            resultDetails.setText("Les données scannées ne correspondent pas à un QR Code MediQR.\n\nDonnées reçues : " + qrData);
        }

        // Refocus so the next scan goes directly into the field
        scanInputField.requestFocus();
    }

    /**
     * Opens a file chooser to load a QR code image and decodes it.
     */
    private void handleLoadFromFile() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Sélectionner une image QR Code");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp")
        );

        File file = chooser.showOpenDialog(loadFileButton.getScene().getWindow());
        if (file == null) {
            return;
        }

        try {
            javafx.scene.image.Image image = new javafx.scene.image.Image(file.toURI().toString());
            previewImageView.setImage(image);

            String qrData = qrCodeService.decodeQRCode(file);
            processDecodedData(qrData);
        } catch (Exception ex) {
            resultLabel.setText("Erreur de décodage");
            resultDetails.setText("Impossible de lire le QR code : " + ex.getMessage());
        }

        scanInputField.requestFocus();
    }

    /**
     * Clears the preview and result area.
     */
    private void handleClear() {
        previewImageView.setImage(null);
        resultLabel.setText("Aucun QR code scanné");
        resultDetails.clear();
        scanInputField.clear();
        scanInputField.requestFocus();
    }

    /**
     * Processes decoded QR data and looks up the matching prescription.
     *
     * @param qrData the raw string decoded from the QR code
     */
    private void processDecodedData(String qrData) {
        resultLabel.setText("QR Code détecté !");
        try {
            Prescription prescription = qrCodeService.parseAndFindPrescription(qrData);
            if (prescription != null) {
                resultDetails.setText(String.format(
                        "Prescription : %s%nPatient SSN : %s%nMédecin RPPS : %s%nStatut : %s",
                        prescription.getNumber(),
                        prescription.getPatientSsn(),
                        prescription.getDoctorRpps(),
                        prescription.getStatus()
                ));
            } else {
                resultDetails.setText("QR Code lu : " + qrData + "\n\nPrescription non trouvée en base de données.");
            }
        } catch (Exception e) {
            resultDetails.setText("Données lues : " + qrData + "\n\nErreur : " + e.getMessage());
        }
    }
}
