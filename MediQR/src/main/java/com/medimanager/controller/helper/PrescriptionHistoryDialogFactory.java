package com.medimanager.controller.helper;

import com.medimanager.controller.helper.PrescriptionDetailsFormatter;
import com.medimanager.model.Patient;
import com.medimanager.model.Prescription;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.function.Consumer;

/**
 * Builds the patient prescription history dialog.
 */
public class PrescriptionHistoryDialogFactory {

    public void show(List<Prescription> history, Patient patient, Consumer<Prescription> onPrescriptionSelected) {
        TableView<Prescription> historyTable = createHistoryTable(history, onPrescriptionSelected);

        VBox content = new VBox(10);
        content.getChildren().addAll(
                new Label("Historique du patient : " +
                        PrescriptionDetailsFormatter.safe(patient == null ? null : patient.getFullName())),
                historyTable,
                new Label("Double-cliquez sur une ligne pour afficher une autre prescription dans cette vue.")
        );

        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Historique patient");
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().add(javafx.scene.control.ButtonType.CLOSE);
        dialog.getDialogPane().setPrefWidth(680);
        dialog.getDialogPane().setPrefHeight(420);
        dialog.showAndWait();
    }

    private TableView<Prescription> createHistoryTable(List<Prescription> history,
                                                       Consumer<Prescription> onPrescriptionSelected) {
        TableView<Prescription> historyTable = new TableView<>();
        historyTable.getColumns().addAll(
                numberColumn(),
                issueColumn(),
                expirationColumn(),
                statusColumn()
        );
        historyTable.setItems(FXCollections.observableArrayList(history));
        historyTable.setPlaceholder(new Label("Aucun historique disponible."));
        historyTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        historyTable.setRowFactory(table -> {
            TableRow<Prescription> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    onPrescriptionSelected.accept(row.getItem());
                }
            });
            return row;
        });
        return historyTable;
    }

    private TableColumn<Prescription, String> numberColumn() {
        TableColumn<Prescription, String> column = new TableColumn<>("Numero");
        column.setCellValueFactory(cellData ->
                new SimpleStringProperty(PrescriptionDetailsFormatter.safe(cellData.getValue().getNumber())));
        column.setPrefWidth(180);
        return column;
    }

    private TableColumn<Prescription, String> issueColumn() {
        TableColumn<Prescription, String> column = new TableColumn<>("Emission");
        column.setCellValueFactory(cellData ->
                new SimpleStringProperty(PrescriptionDetailsFormatter.formatDateTime(cellData.getValue().getIssueDate())));
        column.setPrefWidth(150);
        return column;
    }

    private TableColumn<Prescription, String> expirationColumn() {
        TableColumn<Prescription, String> column = new TableColumn<>("Expiration");
        column.setCellValueFactory(cellData ->
                new SimpleStringProperty(PrescriptionDetailsFormatter.formatDateTime(cellData.getValue().getExpirationDate())));
        column.setPrefWidth(150);
        return column;
    }

    private TableColumn<Prescription, String> statusColumn() {
        TableColumn<Prescription, String> column = new TableColumn<>("Statut");
        column.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getStatus() == null
                        ? "-"
                        : cellData.getValue().getStatus().name()));
        column.setPrefWidth(150);
        return column;
    }
}
