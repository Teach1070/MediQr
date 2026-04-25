package com.medimanager.controller;

import com.medimanager.model.Doctor;
import com.medimanager.model.Patient;
import com.medimanager.model.Prescription;
import com.medimanager.model.PrescriptionItem;
import com.medimanager.service.DoctorService;
import com.medimanager.service.MedicineService;
import com.medimanager.service.PatientService;
import com.medimanager.service.PrescriptionService;
import com.medimanager.service.AuditService;
import com.medimanager.service.QRCodeService;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.time.format.DateTimeFormatter;

/**
 * Controller for the QR code scanning view.
 *
 * Supports two scanning modes:
 * 1. USB handheld scanner (acts as a keyboard, sends text + Enter)
 * 2. Load a QR code image from a file
 *
 * Displays a full prescription summary including patient info, doctor info,
 * and a table of prescribed medicines.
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
    private Button logoutButton;

    @FXML
    private VBox resultContainer;

    @FXML
    private Label prescriptionNumberLabel;

    @FXML
    private Label issueDateLabel;

    @FXML
    private Label expirationDateLabel;

    @FXML
    private Label prescriptionStatusLabel;

    @FXML
    private Label patientNameLabel;

    @FXML
    private Label patientSsnLabel;

    @FXML
    private Label patientBirthDateLabel;

    @FXML
    private Label doctorNameLabel;

    @FXML
    private Label doctorRppsLabel;

    @FXML
    private Label doctorSpecialtyLabel;

    @FXML
    private Label globalCommentLabel;

    @FXML
    private TableView<MedicineRow> medicinesTableView;

    @FXML
    private TableColumn<MedicineRow, String> medicineNameColumn;

    @FXML
    private TableColumn<MedicineRow, String> dosageColumn;

    @FXML
    private TableColumn<MedicineRow, String> frequencyColumn;

    @FXML
    private TableColumn<MedicineRow, String> durationColumn;

    @FXML
    private TableColumn<MedicineRow, Number> prescribedColumn;

    @FXML
    private TableColumn<MedicineRow, Number> remainingColumn;

    private final QRCodeService qrCodeService = new QRCodeService();
    private final PrescriptionService prescriptionService = new PrescriptionService();
    private final PatientService patientService = new PatientService();
    private final DoctorService doctorService = new DoctorService();
    private final MedicineService medicineService = new MedicineService();
    private final AuditService auditService = new AuditService();

    private final ObservableList<MedicineRow> medicineRows = FXCollections.observableArrayList();
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter BIRTH_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /**
     * Buffer used to accumulate keystrokes from the USB handheld scanner.
     * The scanner acts as a keyboard and sends characters in a rapid burst.
     */
    private final StringBuilder scanBuffer = new StringBuilder();
    private long lastKeyTime = 0;
    /**
     * If more than this many milliseconds elapse between two keystrokes,
     * the buffer is reset.  A USB scanner usually sends characters with
     * &lt; 30 ms intervals, while a human types much slower.
     */
    private static final long SCAN_TIMEOUT_MS = 80;

    @FXML
    public void initialize() {
        setupTableColumns();
        medicinesTableView.setItems(medicineRows);
        setupEventHandlers();
        installGlobalScanListener();
        javafx.application.Platform.runLater(() -> scanInputField.requestFocus());
    }

    private void setupTableColumns() {
        medicineNameColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getMedicineName()));
        dosageColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getDosage()));
        frequencyColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getFrequency()));
        durationColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getDuration()));
        prescribedColumn.setCellValueFactory(cellData ->
                new SimpleIntegerProperty(cellData.getValue().getPrescribedQuantity()));
        remainingColumn.setCellValueFactory(cellData ->
                new SimpleIntegerProperty(cellData.getValue().getRemainingQuantity()));
    }

    private void setupEventHandlers() {
        loadFileButton.setOnAction(event -> handleLoadFromFile());
        clearButton.setOnAction(event -> handleClear());
        logoutButton.setOnAction(event -> handleLogout());
        scanInputField.setOnAction(event -> handleScanInput());
    }

    /**
     * Installs a global key listener on the scene so that the USB scanner
     * can inject data without the user having to click inside the text field.
     *
     * <p>The scanner emulates a keyboard and typically ends the barcode with
     * an {@code Enter}.  We accumulate every printable character in a buffer
     * and flush it as soon as Enter is released.</p>
     */
    private void installGlobalScanListener() {
        javafx.application.Platform.runLater(() -> {
            if (scanInputField.getScene() == null) {
                // If the scene is not ready yet, try again on the next pulse.
                scanInputField.sceneProperty().addListener((obs, oldScene, newScene) -> {
                    if (newScene != null) {
                        attachSceneFilter(newScene);
                    }
                });
            } else {
                attachSceneFilter(scanInputField.getScene());
            }
        });
    }

    private void attachSceneFilter(javafx.scene.Scene scene) {
        scene.addEventFilter(KeyEvent.KEY_TYPED, event -> {
            String character = event.getCharacter();
            if (character == null || character.isEmpty()) {
                return;
            }

            long now = System.currentTimeMillis();
            if (now - lastKeyTime > SCAN_TIMEOUT_MS && scanBuffer.length() > 0) {
                // Too slow for a scanner burst – human typing, reset buffer.
                scanBuffer.setLength(0);
            }
            lastKeyTime = now;

            // Only accumulate printable characters (ignore Tab, Escape, arrows, etc.)
            if (!Character.isISOControl(character.charAt(0))) {
                scanBuffer.append(character);
                // Update the text field so the user sees what is being scanned
                scanInputField.setText(scanBuffer.toString());
                scanInputField.positionCaret(scanBuffer.length());
            }
        });

        scene.addEventFilter(KeyEvent.KEY_RELEASED, event -> {
            if (event.getCode() != KeyCode.ENTER) {
                return;
            }

            long now = System.currentTimeMillis();
            boolean wasScanBurst = (now - lastKeyTime <= SCAN_TIMEOUT_MS) || scanBuffer.length() > 0;

            if (wasScanBurst && scanBuffer.length() > 0) {
                String scanned = scanBuffer.toString().trim();
                scanBuffer.setLength(0);
                if (!scanned.isEmpty()) {
                    scanInputField.setText(scanned);
                    processScan(scanned);
                }
            } else {
                // Enter pressed manually inside the text field – let the normal handler deal with it.
                // In that case we read directly from the field.
                String manualText = scanInputField.getText().trim();
                if (!manualText.isEmpty()) {
                    processScan(manualText);
                    scanInputField.clear();
                }
            }
        });
    }

    private void handleScanInput() {
        String qrData = scanInputField.getText().trim();
        scanInputField.clear();
        if (!qrData.isEmpty()) {
            processScan(qrData);
        }
    }

    /**
     * Central entry-point for any scanned or manually-entered QR data.
     */
    private void processScan(String qrData) {
        qrData = qrCodeService.normalizeScannedData(qrData);

        if (qrData == null || qrData.isEmpty()) {
            return;
        }

        if (qrData.startsWith("MEDIQR")) {
            processDecodedDataAsync(qrData);
        } else {
            auditService.logQrCodeScanned(getCurrentUserId(), qrData, false);
            showError("Format inconnu", "Les données scannées ne correspondent pas à un QR Code MediQR.\nDonnées reçues : " + qrData);
        }

        scanInputField.clear();
        javafx.application.Platform.runLater(() -> scanInputField.requestFocus());
    }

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
            processDecodedDataAsync(qrData);
        } catch (Exception ex) {
            auditService.logQrCodeScanned(getCurrentUserId(), file.getName(), false);
            showError("Erreur de décodage", "Impossible de lire le QR code : " + ex.getMessage());
        }

        scanInputField.requestFocus();
    }

    private void handleClear() {
        previewImageView.setImage(null);
        resultContainer.setVisible(false);
        medicineRows.clear();
        scanInputField.clear();
        scanInputField.requestFocus();
    }

    private void processDecodedDataAsync(String qrData) {
        scanInputField.setDisable(true);

        Task<Prescription> task = new Task<>() {
            @Override
            protected Prescription call() throws Exception {
                return qrCodeService.parseAndFindPrescription(qrData);
            }
        };

        task.setOnSucceeded(event -> {
            scanInputField.setDisable(false);
            Prescription prescription = task.getValue();
            if (prescription == null) {
                auditService.logQrCodeScanned(getCurrentUserId(), qrData, false);
                showError("Prescription non trouvée",
                        "QR Code lu : " + qrData + "\n\nAucune prescription correspondante n'existe en base de données.");
            } else {
                auditService.logQrCodeScanned(getCurrentUserId(), prescription.getNumber(), true);
                displayPrescriptionAsync(prescription);
            }
            scanInputField.requestFocus();
        });

        task.setOnFailed(event -> {
            scanInputField.setDisable(false);
            showError("Erreur", "Données lues : " + qrData + "\n\n" + task.getException().getMessage());
            scanInputField.requestFocus();
        });

        new Thread(task).start();
    }

    private void displayPrescriptionAsync(Prescription prescription) {
        resultContainer.setVisible(false);
        medicineRows.clear();

        Task<DisplayData> task = new Task<>() {
            @Override
            protected DisplayData call() throws Exception {
                Patient patient = patientService.getPatientBySSN(prescription.getPatientSsn());
                Doctor doctor = doctorService.getDoctorByRpps(prescription.getDoctorRpps());

                ObservableList<MedicineRow> rows = FXCollections.observableArrayList();
                var items = prescriptionService.getPrescriptionItems(prescription.getId());
                for (PrescriptionItem item : items) {
                    var medicine = medicineService.getMedicineById(item.getMedicineId());
                    String medicineName = medicine != null ? medicine.getName() : "Médicament #" + item.getMedicineId();
                    rows.add(new MedicineRow(
                            medicineName,
                            item.getDosageInstructions(),
                            item.getFrequency(),
                            item.getDuration(),
                            item.getPrescribedQuantity(),
                            item.getRemainingQuantity()
                    ));
                }
                return new DisplayData(patient, doctor, rows);
            }
        };

        task.setOnSucceeded(event -> {
            DisplayData data = task.getValue();
            resultContainer.setVisible(true);
            auditService.logPrescriptionViewed(getCurrentUserId(), prescription);

            // Prescription header
            prescriptionNumberLabel.setText(prescription.getNumber());
            issueDateLabel.setText(prescription.getIssueDate() != null ? prescription.getIssueDate().format(DATE_FORMATTER) : "-");
            expirationDateLabel.setText(prescription.getExpirationDate() != null ? prescription.getExpirationDate().format(DATE_FORMATTER) : "-");
            prescriptionStatusLabel.setText(formatStatus(prescription.getStatus().name()));
            prescriptionStatusLabel.setStyle(getStatusStyle(prescription.getStatus().name()));
            globalCommentLabel.setText(prescription.getGlobalComment() != null ? prescription.getGlobalComment() : "");
            globalCommentLabel.setVisible(prescription.getGlobalComment() != null && !prescription.getGlobalComment().isBlank());

            // Patient
            if (data.patient() != null) {
                patientNameLabel.setText(data.patient().getFullName());
                patientSsnLabel.setText("SSN : " + data.patient().getSocialSecurityNumber());
                patientBirthDateLabel.setText("Né(e) le : " + (data.patient().getBirthDate() != null ? data.patient().getBirthDate().format(BIRTH_FORMATTER) : "-"));
            } else {
                patientNameLabel.setText("Patient inconnu");
                patientSsnLabel.setText("SSN : " + prescription.getPatientSsn());
                patientBirthDateLabel.setText("");
            }

            // Doctor
            if (data.doctor() != null) {
                doctorNameLabel.setText("Dr. " + data.doctor().getFirstName() + " " + data.doctor().getLastName());
                doctorRppsLabel.setText("RPPS : " + data.doctor().getRpps());
                doctorSpecialtyLabel.setText(data.doctor().getSpecialty() != null ? data.doctor().getSpecialty() : "");
            } else {
                doctorNameLabel.setText("Médecin inconnu");
                doctorRppsLabel.setText("RPPS : " + prescription.getDoctorRpps());
                doctorSpecialtyLabel.setText("");
            }

            // Medicines
            medicineRows.setAll(data.rows());
        });

        task.setOnFailed(event -> {
            showError("Erreur", "Impossible d'afficher la prescription : " + task.getException().getMessage());
        });

        new Thread(task).start();
    }

    /**
     * Returns the identifier of the currently authenticated pharmacist.
     * <p>
     * TODO: Replace with real session management once login is implemented.
     *
     * @return the current user id, or "UNKNOWN_PHARMACIST" if no user is logged in
     */
    private void handleLogout() {
        try {
            com.medimanager.service.SessionManager.getInstance().clear();

            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/LoginView.fxml"));
            javafx.scene.Parent root = loader.load();

            javafx.stage.Stage stage = (javafx.stage.Stage) logoutButton.getScene().getWindow();
            stage.setTitle("MediQR - Connexion");
            stage.setScene(new javafx.scene.Scene(root));
            stage.setMinWidth(400);
            stage.setMinHeight(400);
            stage.setResizable(false);
            stage.centerOnScreen();
        } catch (Exception e) {
            showError("Erreur", "Impossible de retourner à l'écran de connexion : " + e.getMessage());
        }
    }

    private String getCurrentUserId() {
        return java.util.Optional.ofNullable(
                com.medimanager.service.SessionManager.getInstance().getCurrentUserId()
        ).orElse("UNKNOWN_PHARMACIST");
    }

    private record DisplayData(Patient patient, Doctor doctor, ObservableList<MedicineRow> rows) {
    }

    private String formatStatus(String status) {
        return switch (status) {
            case "ACTIVE" -> "Active";
            case "EXPIRED" -> "Expirée";
            case "PARTIALLY_DISPENSED" -> "Partiellement délivrée";
            case "DISPENSED" -> "Délivrée";
            case "CANCELLED" -> "Annulée";
            default -> status;
        };
    }

    private String getStatusStyle(String status) {
        return switch (status) {
            case "ACTIVE" -> "-fx-text-fill: #2e7d32; -fx-font-weight: bold;";
            case "EXPIRED", "CANCELLED" -> "-fx-text-fill: #c62828; -fx-font-weight: bold;";
            case "PARTIALLY_DISPENSED" -> "-fx-text-fill: #f9a825; -fx-font-weight: bold;";
            case "DISPENSED" -> "-fx-text-fill: #1565c0; -fx-font-weight: bold;";
            default -> "";
        };
    }

    private void showError(String title, String message) {
        resultContainer.setVisible(false);
        medicineRows.clear();

        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Simple DTO for displaying a prescription item in the TableView.
     */
    public static class MedicineRow {
        private final String medicineName;
        private final String dosage;
        private final String frequency;
        private final String duration;
        private final int prescribedQuantity;
        private final int remainingQuantity;

        public MedicineRow(String medicineName, String dosage, String frequency,
                           String duration, int prescribedQuantity, int remainingQuantity) {
            this.medicineName = medicineName;
            this.dosage = dosage;
            this.frequency = frequency;
            this.duration = duration;
            this.prescribedQuantity = prescribedQuantity;
            this.remainingQuantity = remainingQuantity;
        }

        public String getMedicineName() { return medicineName; }
        public String getDosage() { return dosage; }
        public String getFrequency() { return frequency; }
        public String getDuration() { return duration; }
        public int getPrescribedQuantity() { return prescribedQuantity; }
        public int getRemainingQuantity() { return remainingQuantity; }
    }
}
