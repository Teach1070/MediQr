package com.medimanager.controller;

import com.medimanager.controller.dialog.ScanDialogFactory;
import com.medimanager.controller.scanner.KeyboardScannerHandler;
import com.medimanager.controller.scanner.ScanPrescriptionDataLoader;
import com.medimanager.controller.view.ScanPrescriptionViewBinder;
import com.medimanager.controller.viewmodel.DispenseChoice;
import com.medimanager.controller.viewmodel.ScanDisplayData;
import com.medimanager.controller.viewmodel.ScanMedicineRow;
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
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.List;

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
    private TableView<ScanMedicineRow> medicinesTableView;

    @FXML
    private TableColumn<ScanMedicineRow, String> medicineNameColumn;

    @FXML
    private TableColumn<ScanMedicineRow, String> dosageColumn;

    @FXML
    private TableColumn<ScanMedicineRow, String> frequencyColumn;

    @FXML
    private TableColumn<ScanMedicineRow, String> durationColumn;

    @FXML
    private TableColumn<ScanMedicineRow, Number> prescribedColumn;

    @FXML
    private TableColumn<ScanMedicineRow, Number> remainingColumn;

    private final QRCodeService qrCodeService = new QRCodeService();
    private final PrescriptionService prescriptionService = new PrescriptionService();
    private final PatientService patientService = new PatientService();
    private final DoctorService doctorService = new DoctorService();
    private final MedicineService medicineService = new MedicineService();
    private final AuditService auditService = new AuditService();
    private final PrescriptionValidator prescriptionValidator = new PrescriptionValidator();
    private final DispensationService dispensationService = new DispensationService();
    private final SessionManager sessionManager = SessionManager.getInstance();
    private final ScanDialogFactory scanDialogFactory = new ScanDialogFactory();
    private final ScanPrescriptionDataLoader prescriptionDataLoader =
            new ScanPrescriptionDataLoader(patientService, doctorService, prescriptionService, medicineService);

    private final ObservableList<ScanMedicineRow> medicineRows = FXCollections.observableArrayList();
    private ScanPrescriptionViewBinder prescriptionView;

    private Prescription currentPrescription;
    private ValidationResult currentValidationResult;
    private boolean validationAcceptedForDispense;

    @FXML
    public void initialize() {
        setupPrescriptionView();
        setupEventHandlers();
        resetValidationState();
        new KeyboardScannerHandler(scanInputField, this::processScan).install();
        enforcePharmacistGuard();
        javafx.application.Platform.runLater(() -> scanInputField.requestFocus());
    }

    private void setupPrescriptionView() {
        prescriptionView = new ScanPrescriptionViewBinder(
                resultContainer,
                prescriptionNumberLabel,
                issueDateLabel,
                expirationDateLabel,
                prescriptionStatusLabel,
                patientNameLabel,
                patientSsnLabel,
                patientBirthDateLabel,
                doctorNameLabel,
                doctorRppsLabel,
                doctorSpecialtyLabel,
                globalCommentLabel,
                rejectionWarningLabel,
                medicinesTableView,
                medicineNameColumn,
                dosageColumn,
                frequencyColumn,
                durationColumn,
                prescribedColumn,
                remainingColumn,
                medicineRows
        );
        prescriptionView.setupTableColumns();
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
        prescriptionView.clearResult();
        scanInputField.clear();
        currentPrescription = null;
        resetValidationState();
        if (rejectionWarningLabel != null) {
            prescriptionView.showRejectionWarning(false);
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

        String reason = scanDialogFactory.showRejectionReasonDialog(currentPrescription);
        if (reason == null) {
            return; // utilisateur a annule
        }

        try {
            ValidationResult result = new ValidationResult(currentPrescription);
            prescriptionValidator.rejectDispensation(result, getCurrentUserId(), reason);

            // Recharger la prescription pour mettre a jour le bandeau de refus
            Prescription refreshed = prescriptionService.getPrescriptionByNumber(currentPrescription.getNumber());
            currentPrescription = refreshed;

            if (rejectionWarningLabel != null) {
                prescriptionView.showRejectionWarning(true);
            }

            resetValidationState();
            showInfo("Refus enregistre", "La prescription a ete refusee et le refus a ete enregistre.");
        } catch (RuntimeException e) {
            showError("Erreur", "Impossible d'enregistrer le refus : " + e.getMessage());
        }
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
        prescriptionView.clearResult();

        Task<ScanDisplayData> task = new Task<>() {
            @Override
            protected ScanDisplayData call() {
                return prescriptionDataLoader.load(prescription);
            }
        };

        task.setOnSucceeded(event -> {
            ScanDisplayData data = task.getValue();
            auditService.logPrescriptionViewed(getCurrentUserId(), prescription);
            boolean isRejected = prescriptionService.isPrescriptionRejected(prescription.getId());
            prescriptionView.render(prescription, data, isRejected);
            validateButton.setDisable(false);
            rejectButton.setDisable(false);
            dispenseButton.setDisable(true);
        });

        task.setOnFailed(event ->
                showError("Erreur", "Impossible d'afficher la prescription : " + task.getException().getMessage())
        );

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
                requests.add(new com.medimanager.service.DispensationService.ItemRequest(
                        choice.prescriptionItemId(),
                        choice.quantity()
                ));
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
        List<PrescriptionItem> items = prescriptionService.getPrescriptionItems(currentPrescription.getId());
        if (items.stream().noneMatch(item -> item.getRemainingQuantity() > 0)) {
            showInfo("Dispensation", "Aucun medicament n'est disponible pour la dispensation.");
            return null;
        }

        return scanDialogFactory.showDispenseDialog(items, this::resolveMedicineName);
    }

    private String resolveMedicineName(Integer medicineId) {
        var medicine = medicineService.getMedicineById(medicineId);
        return medicine != null ? medicine.getName() : "Medicament #" + medicineId;
    }

    private boolean showValidationAlertsDialog() {
        ScanDialogFactory.ValidationDecision decision = scanDialogFactory.showValidationAlertsDialog(
                currentPrescription,
                currentValidationResult.getAlerts()
        );

        return switch (decision.action()) {
            case ACCEPT -> acceptValidationAlerts(decision.justification());
            case REJECT -> {
                prescriptionValidator.rejectDispensation(
                        currentValidationResult,
                        getCurrentUserId(),
                        decision.justification()
                );
                showInfo("Validation", "La prescription a ete refusee et le refus a ete journalise.");
                yield false;
            }
            case CANCEL -> false;
        };
    }

    private boolean acceptValidationAlerts(String justification) {
        try {
            prescriptionValidator.acceptDespiteAlerts(
                    currentValidationResult,
                    getCurrentUserId(),
                    justification
            );
            showInfo("Validation", "Validation acceptee. La justification a ete enregistree.");
            return true;
        } catch (RuntimeException e) {
            showError("Justification requise", e.getMessage());
            return showValidationAlertsDialog();
        }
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
}
