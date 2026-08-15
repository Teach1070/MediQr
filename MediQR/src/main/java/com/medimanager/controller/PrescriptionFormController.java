package com.medimanager.controller;

import com.medimanager.controller.helper.PrescriptionMedicineRow;
import com.medimanager.controller.helper.PrescriptionSuccessDialogFactory;
import com.medimanager.model.Doctor;
import com.medimanager.model.Medicine;
import com.medimanager.model.Patient;
import com.medimanager.model.Prescription;
import com.medimanager.model.PrescriptionItem;
import com.medimanager.model.User;
import com.medimanager.model.UserRole;
import com.medimanager.service.DoctorService;
import com.medimanager.service.MedicineService;
import com.medimanager.service.PatientService;
import com.medimanager.service.AuditService;
import com.medimanager.service.PrescriptionService;
import com.medimanager.service.QRCodeService;
import com.medimanager.service.SessionManager;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PrescriptionFormController {

    @FXML
    private DialogPane dialogPane;

    @FXML
    private ButtonType saveButtonType;

    @FXML
    private ComboBox<Patient> patientComboBox;

    @FXML
    private ComboBox<Doctor> doctorComboBox;

    @FXML
    private DatePicker issueDatePicker;

    @FXML
    private DatePicker expirationDatePicker;

    @FXML
    private TextArea globalCommentArea;

    @FXML
    private Button addMedicineLineButton;

    @FXML
    private VBox medicationRowsContainer;

    @FXML
    private Label validationMessageLabel;

    private final PatientService patientService = new PatientService();
    private final DoctorService doctorService = new DoctorService();
    private final MedicineService medicineService = new MedicineService();
    private final PrescriptionService prescriptionService = new PrescriptionService();
    private final QRCodeService qrCodeService = new QRCodeService();
    private final AuditService auditService = new AuditService();
    private final SessionManager sessionManager = SessionManager.getInstance();
    private final PrescriptionSuccessDialogFactory successDialogFactory =
            new PrescriptionSuccessDialogFactory(qrCodeService);

    private final List<PrescriptionMedicineRow> medicineRows = new ArrayList<>();

    private boolean saveClicked;
    private Prescription createdPrescription;
    private String preferredPatientSsn;
    private List<Medicine> cachedMedicines = List.of();

    @FXML
    public void initialize() {
        configureComboBoxes();
        configureDates();
        configureButtons();
        loadReferenceDataAsync();

        Node saveButton = dialogPane.lookupButton(saveButtonType);
        saveButton.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            if (!validateAndSave()) {
                event.consume();
            }
        });
    }

    public static LocalDate calculateExpirationDate(LocalDate issueDate) {
        return issueDate == null ? null : issueDate.plusMonths(3);
    }

    public void setPreferredPatientSsn(String preferredPatientSsn) {
        this.preferredPatientSsn = preferredPatientSsn;
        selectPreferredPatient();
    }

    public boolean isSaveClicked() {
        return saveClicked;
    }

    public Prescription getCreatedPrescription() {
        return createdPrescription;
    }

    private void configureComboBoxes() {
        patientComboBox.setCellFactory(listView -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(Patient item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null :
                        item.getFullName() + " - " + item.getSocialSecurityNumber());
            }
        });
        patientComboBox.setButtonCell(new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(Patient item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null :
                        item.getFullName() + " - " + item.getSocialSecurityNumber());
            }
        });

        doctorComboBox.setCellFactory(listView -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(Doctor item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getDisplayName());
            }
        });
        doctorComboBox.setButtonCell(new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(Doctor item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getDisplayName());
            }
        });
    }

    private void configureDates() {
        issueDatePicker.setValue(LocalDate.now());
        expirationDatePicker.setDisable(true);
        expirationDatePicker.setValue(calculateExpirationDate(issueDatePicker.getValue()));
        issueDatePicker.valueProperty().addListener((obs, oldValue, newValue) ->
                expirationDatePicker.setValue(calculateExpirationDate(newValue)));
    }

    private void configureButtons() {
        addMedicineLineButton.setOnAction(event -> addMedicineRow());
    }

    private void loadReferenceDataAsync() {
        Task<ReferenceData> task = new Task<>() {
            @Override
            protected ReferenceData call() throws Exception {
                List<Patient> patients = patientService.getAllPatients();
                List<Doctor> doctors = doctorService.getActiveDoctors();
                List<Medicine> medicines = medicineService.getActiveMedicines();
                return new ReferenceData(patients, doctors, medicines);
            }
        };

        task.setOnSucceeded(event -> {
            ReferenceData data = task.getValue();
            cachedMedicines = data.medicines();
            patientComboBox.setItems(FXCollections.observableArrayList(data.patients()));
            doctorComboBox.setItems(FXCollections.observableArrayList(data.doctors()));
            selectPreferredPatient();
            selectLoggedDoctor();
            if (patientComboBox.getValue() == null && !data.patients().isEmpty()) {
                patientComboBox.getSelectionModel().selectFirst();
            }
            addMedicineRow();
            enforceDoctorSessionGuard();
        });

        task.setOnFailed(event -> {
            showErrorAlert("Erreur de chargement",
                    "Impossible de charger les données : " + task.getException().getMessage());
        });

        new Thread(task).start();
    }

    private record ReferenceData(List<Patient> patients, List<Doctor> doctors, List<Medicine> medicines) {
    }

    private void selectLoggedDoctor() {
        String currentDoctorRpps = getCurrentDoctorRpps();
        if (currentDoctorRpps == null || doctorComboBox == null) {
            return;
        }
        doctorComboBox.getItems().stream()
                .filter(doctor -> currentDoctorRpps.equals(doctor.getRpps()))
                .findFirst()
                .ifPresentOrElse(doctor -> {
                    doctorComboBox.getSelectionModel().select(doctor);
                    doctorComboBox.setDisable(true);
                }, () -> validationMessageLabel.setText(
                        "Le medecin connecte n'est pas disponible dans la liste des medecins actifs."
                ));
    }

    private void selectPreferredPatient() {
        if (preferredPatientSsn == null || patientComboBox == null) {
            return;
        }
        patientComboBox.getItems().stream()
                .filter(patient -> preferredPatientSsn.equals(patient.getSocialSecurityNumber()))
                .findFirst()
                .ifPresent(patient -> patientComboBox.getSelectionModel().select(patient));
    }

    private void addMedicineRow() {
        PrescriptionMedicineRow medicineRow = new PrescriptionMedicineRow(cachedMedicines, this::removeMedicineRow);
        medicineRows.add(medicineRow);
        medicationRowsContainer.getChildren().add(medicineRow.root());
    }

    private void removeMedicineRow(PrescriptionMedicineRow medicineRow) {
        medicineRows.remove(medicineRow);
        medicationRowsContainer.getChildren().remove(medicineRow.root());
    }

    private boolean validateAndSave() {
        validationMessageLabel.setText("");

        if (!sessionManager.hasRole(UserRole.DOCTOR)) {
            validationMessageLabel.setText("Seul un medecin connecte peut creer une prescription.");
            return false;
        }

        Patient patient = patientComboBox.getValue();
        Doctor doctor = doctorComboBox.getValue();
        LocalDate issueDate = issueDatePicker.getValue();
        LocalDate expirationDate = expirationDatePicker.getValue();

        List<String> errors = new ArrayList<>();
        if (patient == null) {
            errors.add("Le patient est obligatoire.");
        } else if (!patientService.patientExists(patient.getSocialSecurityNumber())) {
            errors.add("Le patient sélectionné n'existe pas.");
        }
        if (doctor == null) {
            errors.add("Le médecin est obligatoire.");
        }
        if (issueDate == null) {
            errors.add("La date d'émission est obligatoire.");
        }
        if (expirationDate == null) {
            errors.add("La date d'expiration est obligatoire.");
        }

        List<PrescriptionItem> items = buildPrescriptionItems(errors);

        if (!errors.isEmpty()) {
            validationMessageLabel.setText(String.join("\n", errors));
            return false;
        }

        Prescription prescription = new Prescription();
        prescription.setPatientSsn(patient.getSocialSecurityNumber());
        prescription.setDoctorRpps(doctor.getRpps());
        prescription.setIssueDate(issueDate.atStartOfDay());
        prescription.setExpirationDate(LocalDateTime.of(expirationDate, java.time.LocalTime.of(23, 59, 59)));
        prescription.setGlobalComment(normalize(globalCommentArea.getText()));

        try {
            createdPrescription = prescriptionService.createPrescription(prescription, items);
            saveClicked = true;
            showSuccessAlert(createdPrescription);
            return true;
        } catch (IllegalArgumentException e) {
            validationMessageLabel.setText(e.getMessage());
            return false;
        } catch (RuntimeException e) {
            showErrorAlert("Impossible de créer la prescription", e.getMessage());
            return false;
        }
    }

    private List<PrescriptionItem> buildPrescriptionItems(List<String> errors) {
        List<PrescriptionItem> items = new ArrayList<>();
        int rowIndex = 1;

        for (PrescriptionMedicineRow medicineRow : medicineRows) {
            if (medicineRow.isCompletelyEmpty()) {
                rowIndex++;
                continue;
            }

            if (medicineRow.getSelectedMedicine() == null) {
                errors.add("La ligne médicament " + rowIndex + " doit contenir un médicament.");
                rowIndex++;
                continue;
            }

            if (medicineRow.getQuantity() <= 0) {
                errors.add("La quantité prescrite de la ligne " + rowIndex + " doit être positive.");
                rowIndex++;
                continue;
            }

            PrescriptionItem item = new PrescriptionItem();
            item.setMedicineId(medicineRow.getSelectedMedicine().getId());
            item.setDosageInstructions(medicineRow.getDosageInstructions());
            item.setFrequency(medicineRow.getFrequency());
            item.setDuration(medicineRow.getDuration());
            item.setPrescribedQuantity(medicineRow.getQuantity());
            item.setDispensedQuantity(0);
            item.setSpecificComment(medicineRow.getSpecificComment());
            items.add(item);
            rowIndex++;
        }

        if (items.isEmpty()) {
            errors.add("Au moins un médicament doit être présent.");
        }

        return items;
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private void showSuccessAlert(Prescription createdPrescription) {
        Doctor selectedDoctor = doctorComboBox.getValue();
        String doctorRpps = selectedDoctor != null ? selectedDoctor.getRpps() : getCurrentDoctorRpps();
        auditService.logQrCodeGenerated(doctorRpps, createdPrescription);
        successDialogFactory.show(createdPrescription);
    }

    private void showErrorAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void enforceDoctorSessionGuard() {
        boolean allowed = sessionManager.hasRole(UserRole.DOCTOR);
        if (!allowed) {
            validationMessageLabel.setText("Acces refuse : seul un medecin connecte peut creer une prescription.");
        }

        patientComboBox.setDisable(!allowed);
        doctorComboBox.setDisable(true);
        issueDatePicker.setDisable(!allowed);
        globalCommentArea.setDisable(!allowed);
        addMedicineLineButton.setDisable(!allowed);
        medicationRowsContainer.setDisable(!allowed);

        Node saveButton = dialogPane.lookupButton(saveButtonType);
        if (saveButton != null) {
            saveButton.setDisable(!allowed);
        }
    }

    private String getCurrentDoctorRpps() {
        return sessionManager.getCurrentUser()
                .filter(user -> user.hasRole(UserRole.DOCTOR))
                .map(User::getId)
                .orElse(null);
    }

}
