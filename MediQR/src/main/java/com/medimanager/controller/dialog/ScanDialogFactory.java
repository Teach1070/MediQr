package com.medimanager.controller.dialog;

import com.medimanager.controller.viewmodel.DispenseChoice;
import com.medimanager.model.Alert;
import com.medimanager.model.Prescription;
import com.medimanager.model.PrescriptionItem;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/**
 * Builds scan workflow dialogs so ScanController stays focused on orchestration.
 */
public class ScanDialogFactory {

    public String showRejectionReasonDialog(Prescription prescription) {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Refus de prescription");
        dialog.setHeaderText("Refuser la prescription : " + prescription.getNumber());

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

        dialog.setResultConverter(buttonType -> buttonType == confirmType ? reasonArea.getText() : null);
        return dialog.showAndWait().orElse(null);
    }

    public List<DispenseChoice> showDispenseDialog(List<PrescriptionItem> items,
                                                   Function<Integer, String> medicineNameResolver) {
        Dialog<List<DispenseChoice>> dialog = new Dialog<>();
        dialog.setTitle("Dispensation des medicaments");
        dialog.setHeaderText("Selectionnez les medicaments a dispenser et les quantites");

        ButtonType validateType = new ButtonType("Valider", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, validateType);

        VBox content = new VBox(10);
        content.setPadding(new javafx.geometry.Insets(10));

        List<DispenseControl> controls = new ArrayList<>();
        for (PrescriptionItem item : items) {
            if (item.getRemainingQuantity() <= 0) {
                continue;
            }

            CheckBox checkBox = new CheckBox();
            checkBox.setSelected(true);

            Label nameLabel = new Label(medicineNameResolver.apply(item.getMedicineId()) +
                    " (" + item.getDosageInstructions() + ")");
            nameLabel.setPrefWidth(250);

            Spinner<Integer> spinner = new Spinner<>(1, item.getRemainingQuantity(), item.getRemainingQuantity());
            spinner.setPrefWidth(80);
            spinner.setEditable(true);

            Label infoLabel = new Label("Reste : " + item.getRemainingQuantity() + " / " + item.getPrescribedQuantity());
            infoLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 11px;");

            HBox row = new HBox(10, checkBox, nameLabel, spinner, infoLabel);
            row.setAlignment(Pos.CENTER_LEFT);
            content.getChildren().add(row);

            controls.add(new DispenseControl(checkBox, spinner, item));
        }

        if (controls.isEmpty()) {
            return List.of();
        }

        dialog.getDialogPane().setContent(content);
        dialog.setResultConverter(buttonType -> buttonType == validateType ? collectDispenseChoices(controls) : null);

        Optional<List<DispenseChoice>> result = dialog.showAndWait();
        return result.orElse(null);
    }

    public ValidationDecision showValidationAlertsDialog(Prescription prescription, List<Alert> alerts) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Alertes pharmacien");
        dialog.setHeaderText("Des alertes ont ete detectees pour cette prescription.");

        ButtonType rejectButton = new ButtonType("Refuser", ButtonBar.ButtonData.CANCEL_CLOSE);
        ButtonType acceptButton = new ButtonType("Accepter malgre les alertes", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(rejectButton, acceptButton);

        ListView<Alert> popupAlerts = new ListView<>(FXCollections.observableArrayList(alerts));
        popupAlerts.setPrefHeight(180);
        popupAlerts.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(Alert item, boolean empty) {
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
        justificationArea.setPromptText("Justification obligatoire si vous acceptez malgre les alertes.");
        justificationArea.setWrapText(true);
        justificationArea.setPrefRowCount(4);

        VBox content = new VBox(10,
                new Label("Prescription : " + prescription.getNumber()),
                popupAlerts,
                new Label("Justification"),
                justificationArea
        );
        dialog.getDialogPane().setContent(content);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isEmpty()) {
            return ValidationDecision.cancel();
        }
        if (result.get() == acceptButton) {
            return ValidationDecision.accept(justificationArea.getText());
        }
        return ValidationDecision.reject(justificationArea.getText());
    }

    private List<DispenseChoice> collectDispenseChoices(List<DispenseControl> controls) {
        List<DispenseChoice> result = new ArrayList<>();
        for (DispenseControl control : controls) {
            if (control.checkBox().isSelected()
                    && control.spinner().getValue() != null
                    && control.spinner().getValue() > 0) {
                result.add(new DispenseChoice(control.item().getId(), control.spinner().getValue()));
            }
        }
        return result;
    }

    private record DispenseControl(CheckBox checkBox, Spinner<Integer> spinner, PrescriptionItem item) {
    }

    public record ValidationDecision(Action action, String justification) {
        public static ValidationDecision accept(String justification) {
            return new ValidationDecision(Action.ACCEPT, justification);
        }

        public static ValidationDecision reject(String justification) {
            return new ValidationDecision(Action.REJECT, justification);
        }

        public static ValidationDecision cancel() {
            return new ValidationDecision(Action.CANCEL, null);
        }
    }

    public enum Action {
        ACCEPT,
        REJECT,
        CANCEL
    }
}
