package com.medimanager.controller;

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
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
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

    private final List<MedicineRow> medicineRows = new ArrayList<>();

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
        MedicineRow medicineRow = new MedicineRow(cachedMedicines);
        medicineRows.add(medicineRow);
        medicationRowsContainer.getChildren().add(medicineRow.root());
    }

    private void removeMedicineRow(MedicineRow medicineRow) {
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

        for (MedicineRow medicineRow : medicineRows) {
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
            item.setDosageInstructions(normalize(medicineRow.dosageField.getText()));
            item.setFrequency(normalize(medicineRow.frequencyField.getText()));
            item.setDuration(normalize(medicineRow.durationField.getText()));
            item.setPrescribedQuantity(medicineRow.getQuantity());
            item.setDispensedQuantity(0);
            item.setSpecificComment(normalize(medicineRow.commentField.getText()));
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

        javafx.scene.image.Image qrImage = generateQrCodeImage(createdPrescription);

        javafx.scene.image.ImageView imageView = new javafx.scene.image.ImageView(qrImage);
        imageView.setFitWidth(250);
        imageView.setFitHeight(250);
        imageView.setPreserveRatio(true);

        javafx.scene.control.Button saveButton = new javafx.scene.control.Button("Sauvegarder l'image QR");
        javafx.scene.control.Label numberLabel = new javafx.scene.control.Label("Numéro : " + createdPrescription.getNumber());
        numberLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14;");

        VBox content = new VBox(15,
                new javafx.scene.control.Label("Prescription créée avec succès !"),
                numberLabel,
                imageView,
                saveButton
        );
        content.setAlignment(javafx.geometry.Pos.CENTER);
        content.setStyle("-fx-padding: 20;");

        Dialog<javafx.scene.control.ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Prescription créée");
        dialog.setHeaderText("Prescription et QR Code générés");
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(javafx.scene.control.ButtonType.OK);

        saveButton.setOnAction(event -> {
            javafx.stage.FileChooser chooser = new javafx.stage.FileChooser();
            chooser.setTitle("Sauvegarder le QR Code");
            chooser.setInitialFileName("QR-" + createdPrescription.getNumber() + ".png");
            chooser.getExtensionFilters().add(
                    new javafx.stage.FileChooser.ExtensionFilter("PNG", "*.png")
            );
            java.io.File file = chooser.showSaveDialog(dialog.getDialogPane().getScene().getWindow());
            if (file != null) {
                try {
                    qrCodeService.saveQRCodeToFile(createdPrescription, file);
                    new Alert(Alert.AlertType.INFORMATION, "Image sauvegardée !").showAndWait();
                } catch (Exception e) {
                    new Alert(Alert.AlertType.ERROR, "Erreur : " + e.getMessage()).showAndWait();
                }
            }
        });

        dialog.showAndWait();
    }

    private javafx.scene.image.Image generateQrCodeImage(Prescription prescription) {
        try {
            java.awt.image.BufferedImage bufferedImage = qrCodeService.generateQRCodeImage(prescription);
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            javax.imageio.ImageIO.write(bufferedImage, "png", out);
            java.io.ByteArrayInputStream in = new java.io.ByteArrayInputStream(out.toByteArray());
            return new javafx.scene.image.Image(in);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate QR code image", e);
        }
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

    private final class MedicineRow {
        private final HBox root = new HBox(10);
        private final ComboBox<Medicine> medicineComboBox = new ComboBox<>();
        private final TextField dosageField = new TextField();
        private final TextField frequencyField = new TextField();
        private final TextField durationField = new TextField();
        private final Spinner<Integer> quantitySpinner = new Spinner<>(1, 999, 1);
        private final TextField commentField = new TextField();
        private final Button removeButton = new Button("Supprimer");

        private MedicineRow(List<Medicine> medicines) {
            medicineComboBox.setItems(FXCollections.observableArrayList(medicines));
            medicineComboBox.setPromptText("Médicament");
            medicineComboBox.setPrefWidth(190);
            medicineComboBox.setMaxWidth(Double.MAX_VALUE);
            medicineComboBox.setCellFactory(listView -> new javafx.scene.control.ListCell<>() {
                @Override
                protected void updateItem(Medicine item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? null : item.getDisplayName());
                }
            });
            medicineComboBox.setButtonCell(new javafx.scene.control.ListCell<>() {
                @Override
                protected void updateItem(Medicine item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? null : item.getDisplayName());
                }
            });

            dosageField.setPromptText("Posologie");
            dosageField.setPrefWidth(150);
            frequencyField.setPromptText("Fréquence");
            frequencyField.setPrefWidth(140);
            durationField.setPromptText("Durée");
            durationField.setPrefWidth(120);
            quantitySpinner.setEditable(true);
            quantitySpinner.setPrefWidth(120);
            commentField.setPromptText("Commentaire spécifique");
            commentField.setPrefWidth(220);
            HBox.setHgrow(commentField, Priority.ALWAYS);

            removeButton.setOnAction(event -> removeMedicineRow(this));

            root.getChildren().addAll(
                    medicineComboBox,
                    dosageField,
                    frequencyField,
                    durationField,
                    quantitySpinner,
                    commentField,
                    removeButton
            );
        }

        private HBox root() {
            return root;
        }

        private Medicine getSelectedMedicine() {
            return medicineComboBox.getValue();
        }

        private int getQuantity() {
            Integer value = quantitySpinner.getValue();
            return value == null ? 0 : value;
        }

        private boolean isCompletelyEmpty() {
            return getSelectedMedicine() == null
                    && normalize(dosageField.getText()) == null
                    && normalize(frequencyField.getText()) == null
                    && normalize(durationField.getText()) == null
                    && getQuantity() == 1
                    && normalize(commentField.getText()) == null;
        }
    }
}
