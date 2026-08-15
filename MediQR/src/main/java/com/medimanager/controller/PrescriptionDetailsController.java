package com.medimanager.controller;

import com.medimanager.controller.helper.PrescriptionDetailsFormatter;
import com.medimanager.controller.helper.PrescriptionDetailsViewBinder;
import com.medimanager.controller.helper.PrescriptionHistoryDialogFactory;
import com.medimanager.controller.helper.PrescriptionQrDialogFactory;
import com.medimanager.dto.PrescriptionDisplayData;
import com.medimanager.dto.PrescriptionItemRow;
import com.medimanager.model.Doctor;
import com.medimanager.model.Medicine;
import com.medimanager.model.Patient;
import com.medimanager.model.Prescription;
import com.medimanager.model.PrescriptionItem;
import com.medimanager.service.DoctorService;
import com.medimanager.service.MedicineService;
import com.medimanager.service.PatientService;
import com.medimanager.service.PrescriptionService;
import com.medimanager.service.QRCodeService;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;

import java.io.IOException;
import java.util.List;
import java.util.logging.Logger;

public class PrescriptionDetailsController {

    private static final Logger LOGGER = Logger.getLogger(PrescriptionDetailsController.class.getName());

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
    private Button viewQrButton;

    @FXML
    private Button viewPatientHistoryButton;

    private final PrescriptionService prescriptionService = new PrescriptionService();
    private final PatientService patientService = new PatientService();
    private final DoctorService doctorService = new DoctorService();
    private final MedicineService medicineService = new MedicineService();
    private final QRCodeService qrCodeService = new QRCodeService();
    private final PrescriptionHistoryDialogFactory historyDialogFactory = new PrescriptionHistoryDialogFactory();
    private final PrescriptionQrDialogFactory qrDialogFactory = new PrescriptionQrDialogFactory(qrCodeService);

    private Prescription prescription;
    private Patient patient;
    private Doctor doctor;
    private PrescriptionDetailsViewBinder viewBinder;

    @FXML
    public void initialize() {
        setupViewBinder();
        resetView();
    }

    private void setupViewBinder() {
        viewBinder = new PrescriptionDetailsViewBinder(
                prescriptionNumberLabel,
                patientLastNameLabel,
                patientFirstNameLabel,
                patientSsnLabel,
                doctorNameLabel,
                doctorRppsLabel,
                issueDateLabel,
                expirationDateLabel,
                globalCommentArea,
                medicationsTableView,
                medicineColumn,
                dosageColumn,
                frequencyColumn,
                durationColumn,
                prescribedQuantityColumn,
                remainingQuantityColumn,
                commentColumn,
                viewQrButton,
                viewPatientHistoryButton
        );
        viewBinder.configureMedicationTable();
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
    private void handleViewQr() {
        if (prescription == null) {
            showInformation("QR", "Aucune prescription n'est chargee.");
            return;
        }

        String qrData = prescription.getQrCodeData();
        if (qrData == null || qrData.isBlank()) {
            showInformation("QR", "Aucune donnee QR n'est disponible pour cette prescription.");
            return;
        }

        try {
            qrDialogFactory.show(prescription, qrData);
        } catch (IOException e) {
            LOGGER.severe("Erreur generation QR code image: " + e.getMessage());
            showError("Erreur", "Impossible de generer l'image QR code.");
        }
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
            historyDialogFactory.show(history, patient, this::setPrescription);
        });

        task.setOnFailed(event -> {
            loadingDialog.close();
            showError("Erreur",
                    "Impossible de charger l'historique : " + task.getException().getMessage());
        });

        new Thread(task).start();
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
            viewBinder.render(prescription, data);
        });

        task.setOnFailed(event -> {
            showError("Erreur",
                    "Impossible de charger les détails : " + task.getException().getMessage());
            resetView();
        });

        new Thread(task).start();
    }

    private PrescriptionItemRow toRow(PrescriptionItem item) {
        Medicine medicine = item.getMedicineId() == null ? null : medicineService.getMedicineById(item.getMedicineId());
        String medicineLabel = medicine == null ? "Medicament #" + item.getMedicineId() : medicine.getDisplayName();

        return new PrescriptionItemRow(
                medicineLabel,
                PrescriptionDetailsFormatter.safe(item.getDosageInstructions()),
                PrescriptionDetailsFormatter.safe(item.getFrequency()),
                PrescriptionDetailsFormatter.safe(item.getDuration()),
                item.getPrescribedQuantity(),
                item.getRemainingQuantity(),
                PrescriptionDetailsFormatter.safe(item.getSpecificComment())
        );
    }

    private void resetView() {
        patient = null;
        doctor = null;
        viewBinder.reset();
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

}
