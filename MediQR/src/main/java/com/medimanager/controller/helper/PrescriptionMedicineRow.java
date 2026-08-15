package com.medimanager.controller.helper;

import com.medimanager.model.Medicine;
import javafx.collections.FXCollections;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

import java.util.List;
import java.util.function.Consumer;

/**
 * JavaFX row used to edit one prescription medicine line.
 */
public class PrescriptionMedicineRow {

    private final HBox root = new HBox(10);
    private final ComboBox<Medicine> medicineComboBox = new ComboBox<>();
    private final TextField dosageField = new TextField();
    private final TextField frequencyField = new TextField();
    private final TextField durationField = new TextField();
    private final Spinner<Integer> quantitySpinner = new Spinner<>(1, 999, 1);
    private final TextField commentField = new TextField();
    private final Button removeButton = new Button("Supprimer");

    public PrescriptionMedicineRow(List<Medicine> medicines, Consumer<PrescriptionMedicineRow> removeHandler) {
        configureMedicineComboBox(medicines);
        configureFields();
        removeButton.setOnAction(event -> removeHandler.accept(this));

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

    public HBox root() {
        return root;
    }

    public Medicine getSelectedMedicine() {
        return medicineComboBox.getValue();
    }

    public int getQuantity() {
        Integer value = quantitySpinner.getValue();
        return value == null ? 0 : value;
    }

    public String getDosageInstructions() {
        return normalize(dosageField.getText());
    }

    public String getFrequency() {
        return normalize(frequencyField.getText());
    }

    public String getDuration() {
        return normalize(durationField.getText());
    }

    public String getSpecificComment() {
        return normalize(commentField.getText());
    }

    public boolean isCompletelyEmpty() {
        return getSelectedMedicine() == null
                && getDosageInstructions() == null
                && getFrequency() == null
                && getDuration() == null
                && getQuantity() == 1
                && getSpecificComment() == null;
    }

    private void configureMedicineComboBox(List<Medicine> medicines) {
        medicineComboBox.setItems(FXCollections.observableArrayList(medicines));
        medicineComboBox.setPromptText("Medicament");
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
    }

    private void configureFields() {
        dosageField.setPromptText("Posologie");
        dosageField.setPrefWidth(150);
        frequencyField.setPromptText("Frequence");
        frequencyField.setPrefWidth(140);
        durationField.setPromptText("Duree");
        durationField.setPrefWidth(120);
        quantitySpinner.setEditable(true);
        quantitySpinner.setPrefWidth(120);
        commentField.setPromptText("Commentaire specifique");
        commentField.setPrefWidth(220);
        HBox.setHgrow(commentField, Priority.ALWAYS);
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
