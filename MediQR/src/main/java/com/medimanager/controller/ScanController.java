package com.medimanager.controller;

import com.medimanager.model.Doctor;
import com.medimanager.model.Patient;
import com.medimanager.model.Prescription;
import com.medimanager.model.PrescriptionItem;
import com.medimanager.model.PrescriptionStatus;
import com.medimanager.model.User;
import com.medimanager.model.UserRole;
import com.medimanager.model.ValidationResult;
import com.medimanager.service.DispensationService;
import com.medimanager.service.DoctorService;
import com.medimanager.service.MedicineService;
import com.medimanager.service.PatientService;
import com.medimanager.service.PrescriptionService;
import com.medimanager.service.AuditService;
import com.medimanager.service.PrescriptionValidator;
import com.medimanager.service.QRCodeService;
import com.medimanager.service.SessionManager;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.List;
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
    private Button validateButton;

    @FXML
    private Button dispenseButton;

    @FXML
    private Button rejectButton;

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
    private Label rejectionWarningLabel;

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
    private final PrescriptionValidator prescriptionValidator = new PrescriptionValidator();
    private final DispensationService dispensationService = new DispensationService();
    private final SessionManager sessionManager = SessionManager.getInstance();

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
    private Prescription currentPrescription;
    private ValidationResult currentValidationResult;
    private boolean validationAcceptedForDispense;

    @FXML
    public void initialize() {
        setupTableColumns();
        medicinesTableView.setItems(medicineRows);
        setupEventHandlers();
        resetValidationState();
        installGlobalScanListener();
        enforcePharmacistGuard();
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
        validateButton.setOnAction(event -> handleValidatePrescription());
        dispenseButton.setOnAction(event -> handleDispensePrescription());
        rejectButton.setOnAction(event -> handleRejectPrescription());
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
        if (!ensurePharmacistAccess()) {
            return;
        }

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
        if (!ensurePharmacistAccess()) {
            return;
        }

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
        currentPrescription = null;
        resetValidationState();
        if (rejectionWarningLabel != null) {
            rejectionWarningLabel.setVisible(false);
            rejectionWarningLabel.setManaged(false);
        }
        scanInputField.requestFocus();
    }

    private void handleRejectPrescription() {
        if (!ensurePharmacistAccess()) {
            return;
        }
        if (currentPrescription == null) {
            showError("Refus impossible", "Aucune prescription n'est actuellement chargee.");
            return;
        }

        String reason = showRejectionReasonDialog();
        if (reason == null) {
            return; // utilisateur a annule
        }

        try {
            ValidationResult result = new ValidationResult(currentPrescription);
            prescriptionValidator.rejectDispensation(result, getCurrentUserId(), reason);

            // Recharger la prescription pour mettre a jour le bandeau de refus
            Prescription refreshed = prescriptionService.getPrescriptionByNumber(currentPrescription.getNumber());
            currentPrescription = refreshed;

            // Afficher le bandeau de refus
            if (rejectionWarningLabel != null) {
                rejectionWarningLabel.setVisible(true);
                rejectionWarningLabel.setManaged(true);
            }

            resetValidationState();
            showInfo("Refus enregistre", "La prescription a ete refusee et le refus a ete enregistre.");
        } catch (RuntimeException e) {
            showError("Erreur", "Impossible d'enregistrer le refus : " + e.getMessage());
        }
    }

    private String showRejectionReasonDialog() {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Refus de prescription");
        dialog.setHeaderText("Refuser la prescription : " + currentPrescription.getNumber());

        ButtonType confirmType = new ButtonType("Refuser", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, confirmType);

        TextArea reasonArea = new TextArea();
        reasonArea.setPromptText("Motif du refus (optionnel)...");
        reasonArea.setWrapText(true);
        reasonArea.setPrefRowCount(4);

        VBox content = new VBox(10,
                new Label("Vous etes sur le point de refuser cette prescription."),
                new Label("Cette action sera enregistree et visible lors d'un futur scan."),
                new Label("Motif du refus :"),
                reasonArea
        );
        content.setPadding(new javafx.geometry.Insets(10));
        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(buttonType -> {
            if (buttonType != confirmType) {
                return null;
            }
            return reasonArea.getText();
        });

        return dialog.showAndWait().orElse(null);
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
                currentPrescription = prescription;
                resetValidationState();
                displayPrescriptionAsync(prescription);
            }
            scanInputField.requestFocus();
        });

        task.setOnFailed(event -> {
            scanInputField.setDisable(false);
            auditService.logQrCodeScanned(getCurrentUserId(), qrData, false);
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
                            item.getId(),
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

            // Rejection warning
            boolean isRejected = prescriptionService.isPrescriptionRejected(prescription.getId());
            rejectionWarningLabel.setVisible(isRejected);
            rejectionWarningLabel.setManaged(isRejected);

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
            validateButton.setDisable(false);
            rejectButton.setDisable(false);
            dispenseButton.setDisable(true);
        });

        task.setOnFailed(event -> {
            showError("Erreur", "Impossible d'afficher la prescription : " + task.getException().getMessage());
        });

        new Thread(task).start();
    }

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
        return sessionManager.getCurrentUser()
                .filter(user -> user.hasRole(UserRole.PHARMACIST))
                .map(User::getId)
                .orElse(null);
    }

    private void handleValidatePrescription() {
        if (!ensurePharmacistAccess()) {
            return;
        }
        if (currentPrescription == null) {
            showError("Validation impossible", "Aucune prescription n'est actuellement chargée.");
            return;
        }

        currentValidationResult = prescriptionValidator.validateForDispensation(currentPrescription);
        validationAcceptedForDispense = false;

        if (!currentValidationResult.hasAlerts()) {
            validationAcceptedForDispense = true;
            dispenseButton.setDisable(false);
            showInfo("Validation", "Prescription validée. Vous pouvez maintenant dispenser les médicaments.");
            return;
        }

        validationAcceptedForDispense = showValidationAlertsDialog();
        dispenseButton.setDisable(!validationAcceptedForDispense);
    }

    private void handleDispensePrescription() {
        if (!ensurePharmacistAccess()) {
            return;
        }
        if (currentPrescription == null) {
            showError("Dispensation impossible", "Aucune prescription n'est actuellement chargée.");
            return;
        }
        if (!validationAcceptedForDispense) {
            handleValidatePrescription();
            if (!validationAcceptedForDispense) {
                return;
            }
        }

        List<DispenseChoice> choices = showDispenseDialog();
        if (choices == null || choices.isEmpty()) {
            return;
        }

        try {
            List<com.medimanager.service.DispensationService.ItemRequest> requests = new java.util.ArrayList<>();
            for (DispenseChoice choice : choices) {
                requests.add(new com.medimanager.service.DispensationService.ItemRequest(choice.prescriptionItemId, choice.quantity));
            }

            dispensationService.dispenseItems(
                    currentPrescription.getNumber(),
                    getCurrentUserId(),
                    requests,
                    "Dispensation effectuée après scan et validation pharmacien"
            );
            Prescription refreshedPrescription = prescriptionService.getPrescriptionByNumber(currentPrescription.getNumber());
            auditService.logDispensationCreated(
                    getCurrentUserId(),
                    refreshedPrescription,
                    "Dispensation effectuée pour " + currentPrescription.getNumber()
            );
            currentPrescription = refreshedPrescription;
            currentValidationResult = null;
            validationAcceptedForDispense = false;
            displayPrescriptionAsync(refreshedPrescription);

            boolean allDispensed = refreshedPrescription.getStatus() == PrescriptionStatus.DISPENSED;
            showInfo("Dispensation",
                    allDispensed
                            ? "Tous les médicaments ont été dispensés avec succès."
                            : "Dispensation partielle effectuée avec succès.");
        } catch (RuntimeException e) {
            showError("Dispensation impossible", e.getMessage());
        }
    }

    private List<DispenseChoice> showDispenseDialog() {
        Dialog<List<DispenseChoice>> dialog = new Dialog<>();
        dialog.setTitle("Dispensation des medicaments");
        dialog.setHeaderText("Selectionnez les medicaments a dispenser et les quantites");

        ButtonType validateType = new ButtonType("Valider", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, validateType);

        VBox content = new VBox(10);
        content.setPadding(new javafx.geometry.Insets(10));

        List<javafx.util.Pair<CheckBox, javafx.util.Pair<Spinner<Integer>, PrescriptionItem>>> controls = new java.util.ArrayList<>();

        List<PrescriptionItem> items = prescriptionService.getPrescriptionItems(currentPrescription.getId());
        for (PrescriptionItem item : items) {
            if (item.getRemainingQuantity() <= 0) {
                continue;
            }

            var medicine = medicineService.getMedicineById(item.getMedicineId());
            String medicineName = medicine != null ? medicine.getName() : "Medicament #" + item.getMedicineId();

            CheckBox cb = new CheckBox();
            cb.setSelected(true);
            Label nameLabel = new Label(medicineName + " (" + item.getDosageInstructions() + ")");
            nameLabel.setPrefWidth(250);

            Spinner<Integer> spinner = new Spinner<>(1, item.getRemainingQuantity(), item.getRemainingQuantity());
            spinner.setPrefWidth(80);
            spinner.setEditable(true);

            Label infoLabel = new Label("Reste : " + item.getRemainingQuantity() + " / " + item.getPrescribedQuantity());
            infoLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 11px;");

            HBox hbox = new HBox(10, cb, nameLabel, spinner, infoLabel);
            hbox.setAlignment(Pos.CENTER_LEFT);
            content.getChildren().add(hbox);

            controls.add(new javafx.util.Pair<>(cb, new javafx.util.Pair<>(spinner, item)));
        }

        if (controls.isEmpty()) {
            showInfo("Dispensation", "Aucun medicament n'est disponible pour la dispensation.");
            return null;
        }

        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(buttonType -> {
            if (buttonType != validateType) {
                return null;
            }
            List<DispenseChoice> result = new java.util.ArrayList<>();
            for (var pair : controls) {
                CheckBox cb = pair.getKey();
                Spinner<Integer> spinner = pair.getValue().getKey();
                PrescriptionItem item = pair.getValue().getValue();
                if (cb.isSelected() && spinner.getValue() != null && spinner.getValue() > 0) {
                    result.add(new DispenseChoice(item.getId(), spinner.getValue()));
                }
            }
            return result;
        });

        java.util.Optional<List<DispenseChoice>> result = dialog.showAndWait();
        return result.orElse(null);
    }

    private boolean showValidationAlertsDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Alertes pharmacien");
        dialog.setHeaderText("Des alertes ont été détectées pour cette prescription.");

        ButtonType rejectButton = new ButtonType("Refuser", ButtonBar.ButtonData.CANCEL_CLOSE);
        ButtonType acceptButton = new ButtonType("Accepter malgré les alertes", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(rejectButton, acceptButton);

        ListView<com.medimanager.model.Alert> popupAlerts =
                new ListView<>(FXCollections.observableArrayList(currentValidationResult.getAlerts()));
        popupAlerts.setPrefHeight(180);
        popupAlerts.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(com.medimanager.model.Alert item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                    return;
                }
                setText("[" + item.getSeverity() + "] " + item.getMessage());
                setStyle("-fx-text-fill: #b71c1c; -fx-font-weight: bold;");
            }
        });

        TextArea justificationArea = new TextArea();
        justificationArea.setPromptText("Justification obligatoire si vous acceptez malgré les alertes.");
        justificationArea.setWrapText(true);
        justificationArea.setPrefRowCount(4);

        VBox content = new VBox(10,
                new Label("Prescription : " + currentPrescription.getNumber()),
                popupAlerts,
                new Label("Justification"),
                justificationArea
        );
        dialog.getDialogPane().setContent(content);

        java.util.Optional<ButtonType> result = dialog.showAndWait();
        if (result.isEmpty()) {
            return false;
        }

        if (result.get() == acceptButton) {
            try {
                prescriptionValidator.acceptDespiteAlerts(
                        currentValidationResult,
                        getCurrentUserId(),
                        justificationArea.getText()
                );
                showInfo("Validation", "Validation acceptée. La justification a été enregistrée.");
                return true;
            } catch (RuntimeException e) {
                showError("Justification requise", e.getMessage());
                return showValidationAlertsDialog();
            }
        }

        prescriptionValidator.rejectDispensation(
                currentValidationResult,
                getCurrentUserId(),
                justificationArea.getText()
        );
        showInfo("Validation", "La prescription a été refusée et le refus a été journalisé.");
        return false;
    }

    private void enforcePharmacistGuard() {
        if (ensurePharmacistAccessSilently()) {
            return;
        }
        scanInputField.setDisable(true);
        loadFileButton.setDisable(true);
        clearButton.setDisable(true);
        validateButton.setDisable(true);
        dispenseButton.setDisable(true);
        javafx.application.Platform.runLater(() -> showError(
                "Accès refusé",
                "Seul un pharmacien connecté peut scanner, valider et dispenser une prescription."
        ));
    }

    private boolean ensurePharmacistAccess() {
        if (ensurePharmacistAccessSilently()) {
            return true;
        }
        showError("Accès refusé", "Aucun pharmacien connecté n'est disponible pour cette action.");
        return false;
    }

    private boolean ensurePharmacistAccessSilently() {
        return sessionManager.hasRole(UserRole.PHARMACIST) && getCurrentUserId() != null;
    }

    private void resetValidationState() {
        currentValidationResult = null;
        validationAcceptedForDispense = false;
        if (validateButton != null) {
            validateButton.setDisable(true);
        }
        if (rejectButton != null) {
            rejectButton.setDisable(true);
        }
        if (dispenseButton != null) {
            dispenseButton.setDisable(true);
        }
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

    private void showInfo(String title, String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Simple DTO for displaying a prescription item in the TableView.
     */
    public static class MedicineRow {
        private final int itemId;
        private final String medicineName;
        private final String dosage;
        private final String frequency;
        private final String duration;
        private final int prescribedQuantity;
        private final int remainingQuantity;

        public MedicineRow(int itemId, String medicineName, String dosage, String frequency,
                           String duration, int prescribedQuantity, int remainingQuantity) {
            this.itemId = itemId;
            this.medicineName = medicineName;
            this.dosage = dosage;
            this.frequency = frequency;
            this.duration = duration;
            this.prescribedQuantity = prescribedQuantity;
            this.remainingQuantity = remainingQuantity;
        }

        public int getItemId() { return itemId; }
        public String getMedicineName() { return medicineName; }
        public String getDosage() { return dosage; }
        public String getFrequency() { return frequency; }
        public String getDuration() { return duration; }
        public int getPrescribedQuantity() { return prescribedQuantity; }
        public int getRemainingQuantity() { return remainingQuantity; }
    }

    private static class DispenseChoice {
        final int prescriptionItemId;
        final int quantity;

        DispenseChoice(int prescriptionItemId, int quantity) {
            this.prescriptionItemId = prescriptionItemId;
            this.quantity = quantity;
        }
    }
}
