package com.medimanager.controller;

import com.medimanager.model.Patient;
import com.medimanager.model.UserRole;
import com.medimanager.service.PatientService;
import com.medimanager.service.SessionManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Controller for the patient list view.
 * Manages the TableView, search bar, and CRUD actions (Create, Read, Update, Delete).
 *
 * Uses JavaFX Tasks for multithreaded database access to keep the UI responsive.
 *
 * @author Adem
 * @version 1.0
 */
public class PatientController {

    @FXML
    private TableView<Patient> patientTableView;

    @FXML
    private TableColumn<Patient, String> ssnColumn;

    @FXML
    private TableColumn<Patient, String> lastNameColumn;

    @FXML
    private TableColumn<Patient, String> firstNameColumn;

    @FXML
    private TableColumn<Patient, String> birthDateColumn;

    @FXML
    private TableColumn<Patient, String> phoneColumn;

    @FXML
    private TableColumn<Patient, String> emailColumn;

    @FXML
    private TextField searchField;

    @FXML
    private Button searchButton;

    @FXML
    private Button clearButton;

    @FXML
    private Button newButton;

    @FXML
    private Button scanButton;

    @FXML
    private Button newPrescriptionButton;

    @FXML
    private Button editButton;

    @FXML
    private Button deleteButton;

    @FXML
    private Button prescriptionsButton;

    @FXML
    private Button auditLogButton;

    @FXML
    private Button logoutButton;

    @FXML
    private Label statusLabel;

    private final PatientService patientService = new PatientService();
    private final ObservableList<Patient> patientList = FXCollections.observableArrayList();
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /**
     * Initializes the controller.
     * Sets up table columns, binds data, and loads patients asynchronously.
     */
    @FXML
    public void initialize() {
        System.out.println("PatientController.initialize() called");
        setupTableColumns();
        patientTableView.setItems(patientList);
        setupEventHandlers();
        loadPatientsAsync();
    }

    private void setupTableColumns() {
        ssnColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getSocialSecurityNumber()));
        lastNameColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getLastName()));
        firstNameColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getFirstName()));
        birthDateColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getBirthDate() != null
                        ? cellData.getValue().getBirthDate().format(DATE_FORMATTER)
                        : ""));
        phoneColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getPhone() != null
                        ? cellData.getValue().getPhone()
                        : ""));
        emailColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getEmail() != null
                        ? cellData.getValue().getEmail()
                        : ""));
    }

    private void setupEventHandlers() {
        searchButton.setOnAction(event -> searchPatientsAsync());
        clearButton.setOnAction(event -> {
            searchField.clear();
            loadPatientsAsync();
        });
        scanButton.setOnAction(event -> handleScanQR());
        newPrescriptionButton.setOnAction(event -> handleNewPrescription());
        newButton.setOnAction(event -> handleNewPatient());
        editButton.setOnAction(event -> handleEditPatient());
        deleteButton.setOnAction(event -> handleDeletePatient());
        prescriptionsButton.setOnAction(event -> handleViewPatientPrescriptions());
        auditLogButton.setOnAction(event -> handleOpenAuditLog());
        logoutButton.setOnAction(event -> handleLogout());

        // Double-click to edit
        patientTableView.setRowFactory(tableView -> {
            TableRow<Patient> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    handleEditPatient(row.getItem());
                }
            });
            return row;
        });
    }

    /**
     * Loads all patients from the database in a background thread.
     */
    private void loadPatientsAsync() {
        System.out.println("loadPatientsAsync() called");
        statusLabel.setVisible(true);
        statusLabel.setText("Chargement des patients...");

        Task<List<Patient>> task = new Task<>() {
            @Override
            protected List<Patient> call() throws Exception {
                List<Patient> patients = patientService.getAllPatients();
                System.out.println("Thread: loaded " + patients.size() + " patients");
                return patients;
            }
        };

        task.setOnSucceeded(event -> {
            List<Patient> result = task.getValue();
            System.out.println("setOnSucceeded: setting " + result.size() + " patients to table");
            patientList.setAll(result);
            patientTableView.refresh();
            statusLabel.setVisible(false);
        });

        task.setOnFailed(event -> {
            Throwable ex = task.getException();
            System.out.println("setOnFailed: " + (ex != null ? ex.getMessage() : "unknown error"));
            statusLabel.setText("Erreur de chargement");
            showAlert(Alert.AlertType.ERROR, "Erreur",
                    "Impossible de charger les patients : " + (ex != null ? ex.getMessage() : "unknown"));
        });

        new Thread(task).start();
    }

    /**
     * Searches patients by name in a background thread.
     */
    private void searchPatientsAsync() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            loadPatientsAsync();
            return;
        }

        statusLabel.setVisible(true);
        statusLabel.setText("Recherche en cours...");

        Task<List<Patient>> task = new Task<>() {
            @Override
            protected List<Patient> call() throws Exception {
                return patientService.searchPatients(query);
            }
        };

        task.setOnSucceeded(event -> {
            patientList.setAll(task.getValue());
            statusLabel.setVisible(false);
        });

        task.setOnFailed(event -> {
            statusLabel.setText("Erreur de recherche");
            showAlert(Alert.AlertType.ERROR, "Erreur",
                    "Impossible de rechercher les patients : " + task.getException().getMessage());
        });

        new Thread(task).start();
    }

    private void handleScanQR() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ScanView.fxml"));
            javafx.scene.Parent root = loader.load();

            javafx.stage.Stage stage = new javafx.stage.Stage();
            stage.setTitle("MediQR - Scanner");
            stage.setScene(new javafx.scene.Scene(root));
            stage.setMinWidth(720);
            stage.setMinHeight(520);
            stage.show();
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur",
                    "Impossible d'ouvrir le scanner QR : " + e.getMessage());
        }
    }

    private void handleNewPatient() {
        showPatientForm(null);
    }

    private void handleNewPrescription() {
        if (!SessionManager.getInstance().hasRole(UserRole.DOCTOR)) {
            showAlert(Alert.AlertType.ERROR, "Acces refuse",
                    "Seul un medecin connecte peut creer une prescription.");
            return;
        }

        Patient selected = patientTableView.getSelectionModel().getSelectedItem();

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/PrescriptionFormView.fxml"));
            DialogPane dialogPane = loader.load();

            PrescriptionFormController controller = loader.getController();
            if (selected != null) {
                controller.setPreferredPatientSsn(selected.getSocialSecurityNumber());
            }

            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setDialogPane(dialogPane);
            dialog.setTitle("Nouvelle prescription");
            dialog.showAndWait();
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur",
                    "Impossible d'ouvrir le formulaire de prescription : " + e.getMessage());
        }
    }

    private void handleEditPatient() {
        Patient selected = patientTableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Sélection requise",
                    "Veuillez sélectionner un patient à modifier.");
            return;
        }
        handleEditPatient(selected);
    }

    private void handleEditPatient(Patient patient) {
        showPatientForm(patient);
    }

    private void handleDeletePatient() {
        Patient selected = patientTableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Sélection requise",
                    "Veuillez sélectionner un patient à supprimer.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation de suppression");
        confirm.setHeaderText("Supprimer le patient ?");
        confirm.setContentText("Êtes-vous sûr de vouloir supprimer " + selected.getFullName() + " ?\n" +
                "Cette action est impossible si le patient possède des prescriptions.");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                Task<Boolean> task = new Task<>() {
                    @Override
                    protected Boolean call() throws Exception {
                        return patientService.deletePatient(selected.getSocialSecurityNumber());
                    }
                };

                task.setOnSucceeded(event -> {
                    if (task.getValue()) {
                        patientList.remove(selected);
                        showAlert(Alert.AlertType.INFORMATION, "Succès",
                                "Patient supprimé avec succès.");
                    } else {
                        showAlert(Alert.AlertType.ERROR, "Erreur",
                                "Impossible de supprimer le patient. Il possède peut-être des prescriptions.");
                    }
                });

                task.setOnFailed(event -> {
                    showAlert(Alert.AlertType.ERROR, "Erreur",
                            "Erreur lors de la suppression : " + task.getException().getMessage());
                });

                new Thread(task).start();
            }
        });
    }

    /**
     * Opens the patient form dialog for creation or edition.
     *
     * @param patient the patient to edit, or null to create a new one
     */
    private void showPatientForm(Patient patient) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/PatientFormView.fxml"));
            DialogPane dialogPane = loader.load();

            PatientFormController controller = loader.getController();
            controller.setPatient(patient);

            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setDialogPane(dialogPane);
            dialog.setTitle(patient == null ? "Nouveau patient" : "Modifier patient");

            dialog.showAndWait().ifPresent(result -> {
                if (result.getButtonData() == ButtonType.OK.getButtonData() && controller.isSaveClicked()) {
                    if (patient == null) {
                        loadPatientsAsync();
                    } else {
                        patientTableView.refresh();
                    }
                }
            });

        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur",
                    "Impossible d'ouvrir le formulaire : " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void handleViewPatientPrescriptions() {
        Patient selected = patientTableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Sélection requise",
                    "Veuillez sélectionner un patient pour voir ses prescriptions.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/PatientPrescriptionsView.fxml"));
            javafx.scene.Parent root = loader.load();

            PatientPrescriptionsController controller = loader.getController();
            controller.setPatient(selected);

            javafx.stage.Stage stage = new javafx.stage.Stage();
            stage.setTitle("MediQR - Prescriptions de " + selected.getFullName());
            stage.setScene(new javafx.scene.Scene(root));
            stage.setMinWidth(800);
            stage.setMinHeight(450);
            stage.show();
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur",
                    "Impossible d'ouvrir les prescriptions : " + e.getMessage());
        }
    }

    private void handleOpenAuditLog() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/AuditLogView.fxml"));
            javafx.scene.Parent root = loader.load();

            javafx.stage.Stage stage = new javafx.stage.Stage();
            stage.setTitle("MediQR - Journal d'Audit");
            stage.setScene(new javafx.scene.Scene(root));
            stage.setMinWidth(900);
            stage.setMinHeight(500);
            stage.show();
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur",
                    "Impossible d'ouvrir le journal d'audit : " + e.getMessage());
        }
    }

    private void handleLogout() {
        try {
            com.medimanager.service.SessionManager.getInstance().clear();

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/LoginView.fxml"));
            javafx.scene.Parent root = loader.load();

            javafx.stage.Stage stage = (javafx.stage.Stage) logoutButton.getScene().getWindow();
            stage.setTitle("MediQR - Connexion");
            stage.setScene(new javafx.scene.Scene(root));
            stage.setMinWidth(400);
            stage.setMinHeight(400);
            stage.setResizable(false);
            stage.centerOnScreen();
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur",
                    "Impossible de retourner à l'écran de connexion : " + e.getMessage());
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
