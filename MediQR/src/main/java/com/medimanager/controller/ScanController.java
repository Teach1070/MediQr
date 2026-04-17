package com.medimanager.controller;

import com.medimanager.model.Doctor;
import com.medimanager.model.Patient;
import com.medimanager.model.Prescription;
import com.medimanager.model.PrescriptionItem;
import com.medimanager.service.DoctorService;
import com.medimanager.service.MedicineService;
import com.medimanager.service.PatientService;
import com.medimanager.service.PrescriptionService;
import com.medimanager.service.QRCodeService;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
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

    private final ObservableList<MedicineRow> medicineRows = FXCollections.observableArrayList();
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter BIRTH_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML
    public void initialize() {
        setupTableColumns();
        medicinesTableView.setItems(medicineRows);
        setupEventHandlers();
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
        scanInputField.setOnAction(event -> handleScanInput());
    }

    private void handleScanInput() {
        String qrData = scanInputField.getText().trim();
        scanInputField.clear();

        if (qrData.isEmpty()) {
            return;
        }

        if (qrData.startsWith("MEDIQR")) {
            processDecodedData(qrData);
        } else {
            showError("Format inconnu", "Les données scannées ne correspondent pas à un QR Code MediQR.\nDonnées reçues : " + qrData);
        }

        scanInputField.requestFocus();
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
            processDecodedData(qrData);
        } catch (Exception ex) {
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

    private void processDecodedData(String qrData) {
        try {
            Prescription prescription = qrCodeService.parseAndFindPrescription(qrData);
            if (prescription == null) {
                showError("Prescription non trouvée", "QR Code lu : " + qrData + "\n\nAucune prescription correspondante n'existe en base de données.");
                return;
            }
            displayPrescription(prescription);
        } catch (Exception e) {
            showError("Erreur", "Données lues : " + qrData + "\n\n" + e.getMessage());
        }
    }

    private void displayPrescription(Prescription prescription) {
        resultContainer.setVisible(true);

        // Prescription header
        prescriptionNumberLabel.setText(prescription.getNumber());
        issueDateLabel.setText(prescription.getIssueDate() != null ? prescription.getIssueDate().format(DATE_FORMATTER) : "-");
        expirationDateLabel.setText(prescription.getExpirationDate() != null ? prescription.getExpirationDate().format(DATE_FORMATTER) : "-");
        prescriptionStatusLabel.setText(formatStatus(prescription.getStatus().name()));
        prescriptionStatusLabel.setStyle(getStatusStyle(prescription.getStatus().name()));
        globalCommentLabel.setText(prescription.getGlobalComment() != null ? prescription.getGlobalComment() : "");
        globalCommentLabel.setVisible(prescription.getGlobalComment() != null && !prescription.getGlobalComment().isBlank());

        // Patient
        Patient patient = patientService.getPatientBySSN(prescription.getPatientSsn());
        if (patient != null) {
            patientNameLabel.setText(patient.getFullName());
            patientSsnLabel.setText("SSN : " + patient.getSocialSecurityNumber());
            patientBirthDateLabel.setText("Né(e) le : " + (patient.getBirthDate() != null ? patient.getBirthDate().format(BIRTH_FORMATTER) : "-"));
        } else {
            patientNameLabel.setText("Patient inconnu");
            patientSsnLabel.setText("SSN : " + prescription.getPatientSsn());
            patientBirthDateLabel.setText("");
        }

        // Doctor
        Doctor doctor = doctorService.getDoctorByRpps(prescription.getDoctorRpps());
        if (doctor != null) {
            doctorNameLabel.setText("Dr. " + doctor.getFirstName() + " " + doctor.getLastName());
            doctorRppsLabel.setText("RPPS : " + doctor.getRpps());
            doctorSpecialtyLabel.setText(doctor.getSpecialty() != null ? doctor.getSpecialty() : "");
        } else {
            doctorNameLabel.setText("Médecin inconnu");
            doctorRppsLabel.setText("RPPS : " + prescription.getDoctorRpps());
            doctorSpecialtyLabel.setText("");
        }

        // Medicines
        medicineRows.clear();
        var items = prescriptionService.getPrescriptionItems(prescription.getId());
        for (PrescriptionItem item : items) {
            var medicine = medicineService.getMedicineById(item.getMedicineId());
            String medicineName = medicine != null ? medicine.getName() : "Médicament #" + item.getMedicineId();
            medicineRows.add(new MedicineRow(
                    medicineName,
                    item.getDosageInstructions(),
                    item.getFrequency(),
                    item.getDuration(),
                    item.getPrescribedQuantity(),
                    item.getRemainingQuantity()
            ));
        }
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
