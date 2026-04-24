package com.medimanager.controller;

import com.medimanager.model.AuditLog;
import com.medimanager.service.AuditService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Controller for the audit log view.
 * <p>
 * Displays all traced actions in a read-only table. Data is loaded
 * asynchronously so the UI stays responsive.
 *
 * @author Adem
 * @version 1.0
 */
public class AuditLogController {

    @FXML
    private TableView<AuditLog> auditTableView;

    @FXML
    private TableColumn<AuditLog, String> timestampColumn;

    @FXML
    private TableColumn<AuditLog, String> userIdColumn;

    @FXML
    private TableColumn<AuditLog, String> userTypeColumn;

    @FXML
    private TableColumn<AuditLog, String> actionColumn;

    @FXML
    private TableColumn<AuditLog, String> entityTypeColumn;

    @FXML
    private TableColumn<AuditLog, String> entityIdColumn;

    @FXML
    private TableColumn<AuditLog, String> detailsColumn;

    @FXML
    private Button refreshButton;

    @FXML
    private Button closeButton;

    @FXML
    private Label statusLabel;

    private final AuditService auditService = new AuditService();
    private final ObservableList<AuditLog> auditLogs = FXCollections.observableArrayList();
    private static final DateTimeFormatter TIMESTAMP_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    /**
     * Initializes the controller.
     * Configures table columns, binds data, and loads logs asynchronously.
     */
    @FXML
    public void initialize() {
        setupTableColumns();
        auditTableView.setItems(auditLogs);
        setupEventHandlers();
        loadAuditLogsAsync();
    }

    private void setupTableColumns() {
        timestampColumn.setCellValueFactory(cellData -> {
            AuditLog log = cellData.getValue();
            String formatted = log.getTimestamp() != null
                    ? log.getTimestamp().format(TIMESTAMP_FORMATTER)
                    : "";
            return new SimpleStringProperty(formatted);
        });

        userIdColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getUserId()));

        userTypeColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getUserType()));

        actionColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getAction()));

        entityTypeColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getEntityType()));

        entityIdColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getEntityId()));

        detailsColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getDetails()));
    }

    private void setupEventHandlers() {
        refreshButton.setOnAction(event -> loadAuditLogsAsync());
        closeButton.setOnAction(event -> closeWindow());
    }

    /**
     * Loads audit logs from the database in a background thread.
     */
    private void loadAuditLogsAsync() {
        statusLabel.setVisible(true);
        statusLabel.setText("Chargement des logs...");

        Task<List<AuditLog>> task = new Task<>() {
            @Override
            protected List<AuditLog> call() throws Exception {
                return auditService.getRecentAuditLogs(500);
            }
        };

        task.setOnSucceeded(event -> {
            auditLogs.setAll(task.getValue());
            statusLabel.setVisible(false);
        });

        task.setOnFailed(event -> {
            statusLabel.setText("Erreur de chargement");
            statusLabel.setVisible(true);
        });

        new Thread(task).start();
    }

    private void closeWindow() {
        Stage stage = (Stage) closeButton.getScene().getWindow();
        if (stage != null) {
            stage.close();
        }
    }
}
