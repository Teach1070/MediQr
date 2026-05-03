package com.medimanager.controller;

import com.medimanager.model.Doctor;
import com.medimanager.model.Patient;
import com.medimanager.model.Prescription;
import com.medimanager.model.User;
import com.medimanager.service.AuditService;
import com.medimanager.service.DoctorService;
import com.medimanager.service.PrescriptionService;
import com.medimanager.service.QRCodeService;
import com.medimanager.service.SessionManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Controller for viewing a patient's prescriptions.
 * <p>
 * Displays all prescriptions for a selected patient in a table.
 * The user can view prescription details or display the QR code directly.
 *
 * @author Adem
 * @version 1.0
 */
public class PatientPrescriptionsController {

    @FXML
    private Label titleLabel;

    @FXML
    private TableView<Prescription> prescriptionsTableView;

    @FXML
    private TableColumn<Prescription, String> numberColumn;

    @FXML
    private TableColumn<Prescription, String> issueDateColumn;

    @FXML
    private TableColumn<Prescription, String> expirationDateColumn;

    @FXML
    private TableColumn<Prescription, String> statusColumn;

    @FXML
    private TableColumn<Prescription, String> doctorColumn;

    @FXML
    private TableColumn<Prescription, String> commentColumn;

    @FXML
    private Button detailsButton;

    @FXML
    private Button qrButton;

    @FXML
    private Button closeButton;

    @FXML
    private Label statusLabel;

    private final PrescriptionService prescriptionService = new PrescriptionService();
    private final DoctorService doctorService = new DoctorService();
    private final QRCodeService qrCodeService = new QRCodeService();
    private final AuditService auditService = new AuditService();
    private final SessionManager sessionManager = SessionManager.getInstance();

    private final ObservableList<Prescription> prescriptions = FXCollections.observableArrayList();
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Patient patient;

    /**
     * Initializes the controller.
     */
    @FXML
    public void initialize() {
        setupTableColumns();
        prescriptionsTableView.setItems(prescriptions);
        setupEventHandlers();
        setupRowFactory();
    }

    /**
     * Sets the patient whose prescriptions should be displayed.
     *
     * @param patient the patient to load prescriptions for
     */
    public void setPatient(Patient patient) {
        this.patient = patient;
        if (patient != null) {
            titleLabel.setText("Prescriptions de " + patient.getFullName());
            loadPrescriptionsAsync();
        }
    }

    private void setupTableColumns() {
        numberColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getNumber()));

        issueDateColumn.setCellValueFactory(cellData -> {
            var date = cellData.getValue().getIssueDate();
            return new SimpleStringProperty(date != null ? date.format(DATE_FORMATTER) : "");
        });

        expirationDateColumn.setCellValueFactory(cellData -> {
            var date = cellData.getValue().getExpirationDate();
            return new SimpleStringProperty(date != null ? date.format(DATE_FORMATTER) : "");
        });

        statusColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(formatStatus(cellData.getValue().getStatus().name())));

        doctorColumn.setCellValueFactory(cellData -> {
            String rpps = cellData.getValue().getDoctorRpps();
            Doctor doctor = doctorService.getDoctorByRpps(rpps);
            String name = doctor != null ? "Dr. " + doctor.getLastName() : rpps;
            return new SimpleStringProperty(name);
        });

        commentColumn.setCellValueFactory(cellData -> {
            String comment = cellData.getValue().getGlobalComment();
            return new SimpleStringProperty(comment != null ? comment : "");
        });
    }

    private void setupEventHandlers() {
        detailsButton.setOnAction(event -> openSelectedPrescriptionDetails());
        qrButton.setOnAction(event -> showQrCodeForSelectedPrescription());
        closeButton.setOnAction(event -> closeWindow());
    }

    private void setupRowFactory() {
        prescriptionsTableView.setRowFactory(tableView -> {
            TableRow<Prescription> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    showQrCodeForPrescription(row.getItem());
                }
            });
            return row;
        });
    }

    private void loadPrescriptionsAsync() {
        if (patient == null) {
            return;
        }

        statusLabel.setVisible(true);
        statusLabel.setText("Chargement...");

        Task<List<Prescription>> task = new Task<>() {
            @Override
            protected List<Prescription> call() throws Exception {
                return prescriptionService.getPatientHistory(patient.getSocialSecurityNumber());
            }
        };

        task.setOnSucceeded(event -> {
            prescriptions.setAll(task.getValue());
            statusLabel.setVisible(false);
        });

        task.setOnFailed(event -> {
            statusLabel.setText("Erreur de chargement");
            showAlert(Alert.AlertType.ERROR, "Erreur",
                    "Impossible de charger les prescriptions : " + task.getException().getMessage());
        });

        new Thread(task).start();
    }

    private void openSelectedPrescriptionDetails() {
        Prescription selected = prescriptionsTableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Sélection requise",
                    "Veuillez sélectionner une prescription.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/PrescriptionDetailsView.fxml"));
            javafx.scene.Parent root = loader.load();

            PrescriptionDetailsController controller = loader.getController();
            controller.setReadOnlyPatientAccess(patient == null ? null : patient.getSocialSecurityNumber());
            controller.setPrescriptionNumber(selected.getNumber());

            Stage stage = new Stage();
            stage.setTitle("MediQR - Détails de la prescription");
            stage.setScene(new Scene(root));
            stage.setMinWidth(900);
            stage.setMinHeight(600);
            stage.show();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur",
                    "Impossible d'ouvrir les détails : " + e.getMessage());
        }
    }

    private void showQrCodeForSelectedPrescription() {
        Prescription selected = prescriptionsTableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Sélection requise",
                    "Veuillez sélectionner une prescription.");
            return;
        }
        showQrCodeForPrescription(selected);
    }

    private void showQrCodeForPrescription(Prescription prescription) {
        try {
            java.awt.image.BufferedImage bufferedImage = qrCodeService.generateQRCodeImage(prescription);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            javax.imageio.ImageIO.write(bufferedImage, "png", out);
            ByteArrayInputStream in = new ByteArrayInputStream(out.toByteArray());
            Image qrImage = new Image(in);

            ImageView imageView = new ImageView(qrImage);
            imageView.setFitWidth(280);
            imageView.setFitHeight(280);
            imageView.setPreserveRatio(true);

            Label numberLabel = new Label("Prescription : " + prescription.getNumber());
            numberLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14;");

            VBox content = new VBox(15, numberLabel, imageView);
            content.setStyle("-fx-alignment: center; -fx-padding: 20;");

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("QR Code");
            alert.setHeaderText("QR Code de la prescription");
            alert.getDialogPane().setContent(content);
            alert.getDialogPane().setPrefSize(380, 420);
            alert.showAndWait();

            auditService.logPrescriptionViewed(getCurrentUserId(), prescription);
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur",
                    "Impossible de générer le QR code : " + e.getMessage());
        }
    }

    private void closeWindow() {
        Stage stage = (Stage) closeButton.getScene().getWindow();
        if (stage != null) {
            stage.close();
        }
    }

    private String formatStatus(String status) {
        return switch (status) {
            case "ACTIVE" -> "Active";
            case "EXPIRED" -> "Expirée";
            case "PARTIALLY_DISPENSED" -> "Partiellement délivrée";
            case "DISPENSED" -> "Délivrée";
            case "CANCELLED" -> "Annulée";
            case "IN_PROGRESS" -> "En cours";
            default -> status;
        };
    }

    private String getCurrentUserId() {
        return sessionManager.getCurrentUser()
                .map(User::getId)
                .orElse(patient == null ? "PATIENT_ACCESS" : patient.getSocialSecurityNumber());
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
