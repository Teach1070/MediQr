package com.medimanager.controller;

import com.medimanager.model.Medicine;
import com.medimanager.model.Prescription;
import com.medimanager.model.PrescriptionItem;
import com.medimanager.service.MedicineService;
import com.medimanager.service.PrescriptionService;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

/**
 * Dedicated dispensation dialog used by pharmacists to select medicines
 * and quantities for a prescription.
 */
public class DispensationController {

    @FXML
    private Label prescriptionNumberLabel;

    @FXML
    private Label patientSsnLabel;

    @FXML
    private Label statusLabel;

    @FXML
    private VBox itemsContainer;

    @FXML
    private ScrollPane itemsScrollPane;

    @FXML
    private TextArea commentArea;

    @FXML
    private Button confirmButton;

    @FXML
    private Button cancelButton;

    private final MedicineService medicineService = new MedicineService();
    private final PrescriptionService prescriptionService = new PrescriptionService();

    private final List<ItemControl> itemControls = new ArrayList<>();

    private Prescription prescription;
    private boolean confirmed;

    @FXML
    public void initialize() {
        itemsScrollPane.setFitToWidth(true);
        confirmButton.setOnAction(event -> handleConfirm());
        cancelButton.setOnAction(event -> close(false));
    }

    public void setPrescription(Prescription prescription) {
        this.prescription = prescription;
        loadPrescriptionItems();
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public String getComment() {
        return commentArea.getText() == null ? "" : commentArea.getText().trim();
    }

    public List<com.medimanager.service.DispensationService.ItemRequest> getSelectedRequests() {
        List<com.medimanager.service.DispensationService.ItemRequest> requests = new ArrayList<>();
        for (ItemControl control : itemControls) {
            if (!control.checkbox().isSelected()) {
                continue;
            }
            Integer quantity = control.spinner().getValue();
            if (quantity == null || quantity <= 0) {
                continue;
            }
            requests.add(new com.medimanager.service.DispensationService.ItemRequest(
                    control.item().getId(),
                    quantity
            ));
        }
        return requests;
    }

    private void loadPrescriptionItems() {
        itemControls.clear();
        itemsContainer.getChildren().clear();

        if (prescription == null) {
            prescriptionNumberLabel.setText("-");
            patientSsnLabel.setText("-");
            statusLabel.setText("-");
            confirmButton.setDisable(true);
            return;
        }

        prescriptionNumberLabel.setText(prescription.getNumber());
        patientSsnLabel.setText(prescription.getPatientSsn());
        statusLabel.setText(prescription.getStatus() == null ? "-" : prescription.getStatus().name());

        List<PrescriptionItem> items = prescriptionService.getPrescriptionItems(prescription.getId());
        for (PrescriptionItem item : items) {
            if (item.getRemainingQuantity() <= 0) {
                continue;
            }

            Medicine medicine = item.getMedicineId() == null ? null : medicineService.getMedicineById(item.getMedicineId());
            String medicineName = medicine == null ? "Medicament #" + item.getMedicineId() : medicine.getDisplayName();

            CheckBox checkbox = new CheckBox();
            checkbox.setSelected(true);

            Label medicineLabel = new Label(medicineName);
            medicineLabel.setStyle("-fx-font-weight: bold;");
            medicineLabel.setMinWidth(220);

            Label detailsLabel = new Label(buildDetails(item));
            detailsLabel.setWrapText(true);
            detailsLabel.setMaxWidth(Double.MAX_VALUE);

            Spinner<Integer> spinner = new Spinner<>(1, item.getRemainingQuantity(), item.getRemainingQuantity());
            spinner.setEditable(true);
            spinner.setPrefWidth(90);

            checkbox.selectedProperty().addListener((obs, oldValue, selected) -> spinner.setDisable(!selected));

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            HBox headerRow = new HBox(10, checkbox, medicineLabel, spacer, new Label("Qte"), spinner);
            VBox row = new VBox(4, headerRow, detailsLabel);
            row.setStyle("-fx-padding: 10; -fx-background-color: #f7f7f7; -fx-background-radius: 6;");

            itemsContainer.getChildren().add(row);
            itemControls.add(new ItemControl(item, checkbox, spinner));
        }

        if (itemControls.isEmpty()) {
            confirmButton.setDisable(true);
            itemsContainer.getChildren().add(new Label("Aucun medicament restant a dispenser."));
        } else {
            confirmButton.setDisable(false);
        }
    }

    private String buildDetails(PrescriptionItem item) {
        List<String> parts = new ArrayList<>();
        if (item.getDosageInstructions() != null && !item.getDosageInstructions().isBlank()) {
            parts.add("Posologie: " + item.getDosageInstructions());
        }
        if (item.getFrequency() != null && !item.getFrequency().isBlank()) {
            parts.add("Frequence: " + item.getFrequency());
        }
        if (item.getDuration() != null && !item.getDuration().isBlank()) {
            parts.add("Duree: " + item.getDuration());
        }
        parts.add("Prescrit: " + item.getPrescribedQuantity());
        parts.add("Reste: " + item.getRemainingQuantity());
        if (item.getSpecificComment() != null && !item.getSpecificComment().isBlank()) {
            parts.add("Commentaire: " + item.getSpecificComment());
        }
        return String.join(" | ", parts);
    }

    private void handleConfirm() {
        if (getSelectedRequests().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Selection requise",
                    "Selectionnez au moins un medicament avec une quantite a dispenser.");
            return;
        }
        close(true);
    }

    private void close(boolean confirmed) {
        this.confirmed = confirmed;
        Stage stage = (Stage) confirmButton.getScene().getWindow();
        if (stage != null) {
            stage.close();
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private record ItemControl(PrescriptionItem item, CheckBox checkbox, Spinner<Integer> spinner) {
    }
}
