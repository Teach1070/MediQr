package com.medimanager.controller;

import com.medimanager.model.Doctor;
import com.medimanager.model.Medicine;
import com.medimanager.model.Patient;
import com.medimanager.model.Prescription;
import com.medimanager.model.PrescriptionItem;
import com.medimanager.service.DoctorService;
import com.medimanager.service.MedicineService;
import com.medimanager.service.PatientService;
import com.medimanager.service.PrescriptionService;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.print.PrinterJob;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PrescriptionDetailsController {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML
    private BorderPane rootPane;

    @FXML
    private Label prescriptionNumberLabel;

    @FXML
    private Label patientLastNameLabel;

    @FXML
    private Label patientFirstNameLabel;

    @FXML
    private Label patientSsnLabel;

    @FXML
    private Label doctorNameLabel;

    @FXML
    private Label doctorRppsLabel;

    @FXML
    private Label issueDateLabel;

    @FXML
    private Label expirationDateLabel;

    @FXML
    private TextArea globalCommentArea;

    @FXML
    private TableView<PrescriptionItemRow> medicationsTableView;

    @FXML
    private TableColumn<PrescriptionItemRow, String> medicineColumn;

    @FXML
    private TableColumn<PrescriptionItemRow, String> dosageColumn;

    @FXML
    private TableColumn<PrescriptionItemRow, String> frequencyColumn;

    @FXML
    private TableColumn<PrescriptionItemRow, String> durationColumn;

    @FXML
    private TableColumn<PrescriptionItemRow, Number> prescribedQuantityColumn;

    @FXML
    private TableColumn<PrescriptionItemRow, Number> remainingQuantityColumn;

    @FXML
    private TableColumn<PrescriptionItemRow, String> commentColumn;

    @FXML
    private Button printButton;

    @FXML
    private Button viewQrButton;

    @FXML
    private Button viewPatientHistoryButton;

    private final PrescriptionService prescriptionService = new PrescriptionService();
    private final PatientService patientService = new PatientService();
    private final DoctorService doctorService = new DoctorService();
    private final MedicineService medicineService = new MedicineService();

    private Prescription prescription;
    private Patient patient;
    private Doctor doctor;

    @FXML
    public void initialize() {
        configureTable();
        resetView();
    }

    public void setPrescription(Prescription prescription) {
        this.prescription = prescription;
        refreshView();
    }

    public void setPrescriptionNumber(String prescriptionNumber) {
        if (prescriptionNumber == null) {
            setPrescription(null);
            return;
        }
        Task<Prescription> task = new Task<>() {
            @Override
            protected Prescription call() throws Exception {
                return prescriptionService.getPrescriptionByNumber(prescriptionNumber);
            }
        };
        task.setOnSucceeded(event -> setPrescription(task.getValue()));
        task.setOnFailed(event -> showError("Erreur",
                "Impossible de charger la prescription : " + task.getException().getMessage()));
        new Thread(task).start();
    }

    @FXML
    private void handlePrint() {
        if (prescription == null) {
            showInformation("Impression", "Aucune prescription n'est chargée.");
            return;
        }

        PrinterJob printerJob = PrinterJob.createPrinterJob();
        if (printerJob == null) {
            showInformation("Impression", "Aucune imprimante n'est disponible.");
            return;
        }

        if (!printerJob.showPrintDialog(rootPane.getScene() == null ? null : rootPane.getScene().getWindow())) {
            return;
        }

        boolean success = printerJob.printPage(rootPane);
        if (success) {
            printerJob.endJob();
            showInformation("Impression", "La prescription a été envoyée à l'impression.");
        } else {
            showError("Impression impossible", "L'impression de la prescription a échoué.");
        }
    }

    @FXML
    private void handleViewQr() {
        if (prescription == null) {
            showInformation("QR", "Aucune prescription n'est chargée.");
            return;
        }

        String qrData = prescription.getQrCodeData();
        if (qrData == null || qrData.isBlank()) {
            showInformation("QR", "Aucune donnée QR n'est disponible pour cette prescription.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Voir QR");
        alert.setHeaderText("Données QR de la prescription");
        alert.setContentText(qrData + "\n\nAffichage graphique du QR non branché pour le moment.");
        alert.showAndWait();
    }

    @FXML
    private void handleViewPatientHistory() {
        if (prescription == null) {
            showInformation("Historique patient", "Aucune prescription n'est chargée.");
            return;
        }

        Dialog<Void> loadingDialog = new Dialog<>();
        loadingDialog.setTitle("Chargement...");
        loadingDialog.getDialogPane().setContent(new Label("Chargement de l'historique..."));
        loadingDialog.getDialogPane().getButtonTypes().add(javafx.scene.control.ButtonType.CANCEL);
        loadingDialog.show();

        Task<List<Prescription>> task = new Task<>() {
            @Override
            protected List<Prescription> call() throws Exception {
                return prescriptionService.getPatientHistory(prescription.getPatientSsn());
            }
        };

        task.setOnSucceeded(event -> {
            loadingDialog.close();
            List<Prescription> history = task.getValue();
            showPatientHistoryDialog(history);
        });

        task.setOnFailed(event -> {
            loadingDialog.close();
            showError("Erreur",
                    "Impossible de charger l'historique : " + task.getException().getMessage());
        });

        new Thread(task).start();
    }

    private void showPatientHistoryDialog(List<Prescription> history) {
        TableView<Prescription> historyTable = new TableView<>();
        TableColumn<Prescription, String> numberColumn = new TableColumn<>("Numéro");
        numberColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(safe(cellData.getValue().getNumber())));
        numberColumn.setPrefWidth(180);

        TableColumn<Prescription, String> issueColumn = new TableColumn<>("Émission");
        issueColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(formatDateTime(cellData.getValue().getIssueDate())));
        issueColumn.setPrefWidth(150);

        TableColumn<Prescription, String> expirationColumn = new TableColumn<>("Expiration");
        expirationColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(formatDateTime(cellData.getValue().getExpirationDate())));
        expirationColumn.setPrefWidth(150);

        TableColumn<Prescription, String> statusColumn = new TableColumn<>("Statut");
        statusColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getStatus() == null
                        ? "-"
                        : cellData.getValue().getStatus().name()));
        statusColumn.setPrefWidth(150);

        historyTable.getColumns().addAll(numberColumn, issueColumn, expirationColumn, statusColumn);
        historyTable.setItems(FXCollections.observableArrayList(history));
        historyTable.setPlaceholder(new Label("Aucun historique disponible."));
        historyTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        historyTable.setRowFactory(table -> {
            TableRow<Prescription> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    setPrescription(row.getItem());
                }
            });
            return row;
        });

        VBox content = new VBox(10);
        content.getChildren().addAll(
                new Label("Historique du patient : " + safe(patient == null ? null : patient.getFullName())),
                historyTable,
                new Label("Double-cliquez sur une ligne pour afficher une autre prescription dans cette vue.")
        );

        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Historique patient");
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().add(javafx.scene.control.ButtonType.CLOSE);
        dialog.getDialogPane().setPrefWidth(680);
        dialog.getDialogPane().setPrefHeight(420);
        dialog.showAndWait();
    }

    private void configureTable() {
        medicineColumn.setCellValueFactory(cellData -> cellData.getValue().medicineProperty());
        dosageColumn.setCellValueFactory(cellData -> cellData.getValue().dosageProperty());
        frequencyColumn.setCellValueFactory(cellData -> cellData.getValue().frequencyProperty());
        durationColumn.setCellValueFactory(cellData -> cellData.getValue().durationProperty());
        prescribedQuantityColumn.setCellValueFactory(cellData -> cellData.getValue().prescribedQuantityProperty());
        remainingQuantityColumn.setCellValueFactory(cellData -> cellData.getValue().remainingQuantityProperty());
        commentColumn.setCellValueFactory(cellData -> cellData.getValue().commentProperty());
        medicationsTableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    private void refreshView() {
        if (prescription == null) {
            resetView();
            return;
        }

        Task<PrescriptionDisplayData> task = new Task<>() {
            @Override
            protected PrescriptionDisplayData call() throws Exception {
                Patient p = patientService.getPatientBySSN(prescription.getPatientSsn());
                Doctor d = doctorService.getDoctorByRpps(prescription.getDoctorRpps());
                List<PrescriptionItemRow> rows = prescription.getId() == null
                        ? List.of()
                        : prescriptionService.getPrescriptionItems(prescription.getId()).stream()
                        .map(PrescriptionDetailsController.this::toRow)
                        .toList();
                return new PrescriptionDisplayData(p, d, rows);
            }
        };

        task.setOnSucceeded(event -> {
            PrescriptionDisplayData data = task.getValue();
            patient = data.patient();
            doctor = data.doctor();

            prescriptionNumberLabel.setText(safe(prescription.getNumber()));
            patientLastNameLabel.setText(patient == null ? "-" : safe(patient.getLastName()));
            patientFirstNameLabel.setText(patient == null ? "-" : safe(patient.getFirstName()));
            patientSsnLabel.setText(patient == null ? safe(prescription.getPatientSsn()) : safe(patient.getSocialSecurityNumber()));
            doctorNameLabel.setText(doctor == null ? "-" : buildDoctorName(doctor));
            doctorRppsLabel.setText(doctor == null ? safe(prescription.getDoctorRpps()) : safe(doctor.getRpps()));
            issueDateLabel.setText(formatDateTime(prescription.getIssueDate()));
            expirationDateLabel.setText(formatDateTime(prescription.getExpirationDate()));
            globalCommentArea.setText(safe(prescription.getGlobalComment()));
            medicationsTableView.setItems(FXCollections.observableArrayList(data.rows()));

            printButton.setDisable(false);
            viewQrButton.setDisable(false);
            viewPatientHistoryButton.setDisable(false);
        });

        task.setOnFailed(event -> {
            showError("Erreur",
                    "Impossible de charger les détails : " + task.getException().getMessage());
            resetView();
        });

        new Thread(task).start();
    }

    private record PrescriptionDisplayData(Patient patient, Doctor doctor, List<PrescriptionItemRow> rows) {
    }

    private PrescriptionItemRow toRow(PrescriptionItem item) {
        Medicine medicine = item.getMedicineId() == null ? null : medicineService.getMedicineById(item.getMedicineId());
        String medicineLabel = medicine == null ? "Médicament #" + item.getMedicineId() : medicine.getDisplayName();

        return new PrescriptionItemRow(
                medicineLabel,
                safe(item.getDosageInstructions()),
                safe(item.getFrequency()),
                safe(item.getDuration()),
                item.getPrescribedQuantity(),
                item.getRemainingQuantity(),
                safe(item.getSpecificComment())
        );
    }

    private void resetView() {
        patient = null;
        doctor = null;

        prescriptionNumberLabel.setText("-");
        patientLastNameLabel.setText("-");
        patientFirstNameLabel.setText("-");
        patientSsnLabel.setText("-");
        doctorNameLabel.setText("-");
        doctorRppsLabel.setText("-");
        issueDateLabel.setText("-");
        expirationDateLabel.setText("-");
        globalCommentArea.setText("");
        medicationsTableView.setItems(FXCollections.emptyObservableList());

        printButton.setDisable(true);
        viewQrButton.setDisable(true);
        viewPatientHistoryButton.setDisable(true);
    }

    private String buildDoctorName(Doctor doctor) {
        String firstName = doctor.getFirstName() == null ? "" : doctor.getFirstName().trim();
        String lastName = doctor.getLastName() == null ? "" : doctor.getLastName().trim();
        String fullName = (firstName + " " + lastName).trim();
        return fullName.isEmpty() ? "-" : fullName;
    }

    private String formatDateTime(LocalDateTime value) {
        return value == null ? "-" : DATE_TIME_FORMATTER.format(value);
    }

    private String safe(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }

    private void showInformation(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static final class PrescriptionItemRow {
        private final SimpleStringProperty medicine;
        private final SimpleStringProperty dosage;
        private final SimpleStringProperty frequency;
        private final SimpleStringProperty duration;
        private final SimpleIntegerProperty prescribedQuantity;
        private final SimpleIntegerProperty remainingQuantity;
        private final SimpleStringProperty comment;

        private PrescriptionItemRow(String medicine,
                                    String dosage,
                                    String frequency,
                                    String duration,
                                    int prescribedQuantity,
                                    int remainingQuantity,
                                    String comment) {
            this.medicine = new SimpleStringProperty(medicine);
            this.dosage = new SimpleStringProperty(dosage);
            this.frequency = new SimpleStringProperty(frequency);
            this.duration = new SimpleStringProperty(duration);
            this.prescribedQuantity = new SimpleIntegerProperty(prescribedQuantity);
            this.remainingQuantity = new SimpleIntegerProperty(remainingQuantity);
            this.comment = new SimpleStringProperty(comment);
        }

        public SimpleStringProperty medicineProperty() {
            return medicine;
        }

        public SimpleStringProperty dosageProperty() {
            return dosage;
        }

        public SimpleStringProperty frequencyProperty() {
            return frequency;
        }

        public SimpleStringProperty durationProperty() {
            return duration;
        }

        public SimpleIntegerProperty prescribedQuantityProperty() {
            return prescribedQuantity;
        }

        public SimpleIntegerProperty remainingQuantityProperty() {
            return remainingQuantity;
        }

        public SimpleStringProperty commentProperty() {
            return comment;
        }
    }
}
