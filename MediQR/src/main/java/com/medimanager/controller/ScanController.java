package com.medimanager.controller;

import com.github.sarxos.webcam.Webcam;
import com.github.sarxos.webcam.WebcamResolution;
import com.medimanager.model.Prescription;
import com.medimanager.service.PrescriptionService;
import com.medimanager.service.QRCodeService;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;

import java.awt.image.BufferedImage;
import java.io.File;

/**
 * Controller for the QR code scanning view.
 *
 * Supports two scanning modes:
 * 1. Load a QR code image from a file
 * 2. Use the webcam to capture and decode a QR code live
 */
public class ScanController {

    @FXML
    private ImageView previewImageView;

    @FXML
    private Button loadFileButton;

    @FXML
    private Button startWebcamButton;

    @FXML
    private Button captureButton;

    @FXML
    private Label resultLabel;

    @FXML
    private TextArea resultDetails;

    private final QRCodeService qrCodeService = new QRCodeService();
    private final PrescriptionService prescriptionService = new PrescriptionService();

    private Webcam webcam;
    private volatile boolean webcamRunning = false;
    private Thread webcamThread;

    @FXML
    public void initialize() {
        captureButton.setDisable(true);
        setupEventHandlers();
    }

    private void setupEventHandlers() {
        loadFileButton.setOnAction(event -> handleLoadFromFile());
        startWebcamButton.setOnAction(event -> toggleWebcam());
        captureButton.setOnAction(event -> handleCapture());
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
    }

    /**
     * Toggles the webcam preview on or off.
     */
    private void toggleWebcam() {
        if (webcamRunning) {
            stopWebcam();
        } else {
            startWebcam();
        }
    }

    /**
     * Starts the webcam and displays a live preview.
     */
    private void startWebcam() {
        try {
            webcam = Webcam.getDefault();
            if (webcam == null) {
                resultLabel.setText("Aucune webcam détectée");
                resultDetails.setText("Vérifiez qu'une webcam est bien connectée à votre ordinateur.");
                return;
            }

            webcam.setViewSize(WebcamResolution.VGA.getSize());
            webcam.open();
            webcamRunning = true;

            Platform.runLater(() -> {
                startWebcamButton.setText("Arrêter la webcam");
                captureButton.setDisable(false);
            });

            webcamThread = new Thread(this::webcamLoop);
            webcamThread.setDaemon(true);
            webcamThread.start();

            resultLabel.setText("Webcam active");
            resultDetails.clear();
        } catch (Exception e) {
            resultLabel.setText("Erreur webcam");
            resultDetails.setText("Impossible de démarrer la webcam : " + e.getMessage());
        }
    }

    /**
     * Loop that continuously grabs frames from the webcam.
     */
    private void webcamLoop() {
        while (webcamRunning) {
            try {
                BufferedImage image = webcam.getImage();
                if (image != null) {
                    Platform.runLater(() ->
                            previewImageView.setImage(SwingFXUtils.toFXImage(image, null))
                    );
                }
                Thread.sleep(50);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    /**
     * Stops the webcam and cleans up resources.
     */
    private void stopWebcam() {
        webcamRunning = false;
        if (webcamThread != null) {
            webcamThread.interrupt();
        }
        if (webcam != null) {
            webcam.close();
        }

        Platform.runLater(() -> {
            startWebcamButton.setText("Démarrer la webcam");
            captureButton.setDisable(true);
            previewImageView.setImage(null);
        });
    }

    /**
     * Captures the current webcam frame and attempts to decode a QR code.
     */
    private void handleCapture() {
        if (webcam == null || !webcam.isOpen()) {
            return;
        }

        BufferedImage image = webcam.getImage();
        if (image == null) {
            resultLabel.setText("Erreur capture");
            resultDetails.setText("Impossible de capturer une image depuis la webcam.");
            return;
        }

        try {
            String qrData = qrCodeService.decodeQRCode(image);
            processDecodedData(qrData);
            stopWebcam();
        } catch (Exception ex) {
            resultLabel.setText("Aucun QR code détecté");
            resultDetails.setText("L'image capturée ne contient pas de QR code lisible. Réessayez.");
        }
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
