package com.medimanager.controller.helper;

import com.medimanager.controller.helper.PrescriptionDetailsFormatter;
import com.medimanager.dto.PrescriptionDisplayData;
import com.medimanager.dto.PrescriptionItemRow;
import com.medimanager.model.Prescription;
import javafx.collections.FXCollections;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;

/**
 * Binds prescription details data to the JavaFX controls.
 */
public class PrescriptionDetailsViewBinder {

    private final Label prescriptionNumberLabel;
    private final Label patientLastNameLabel;
    private final Label patientFirstNameLabel;
    private final Label patientSsnLabel;
    private final Label doctorNameLabel;
    private final Label doctorRppsLabel;
    private final Label issueDateLabel;
    private final Label expirationDateLabel;
    private final TextArea globalCommentArea;
    private final TableView<PrescriptionItemRow> medicationsTableView;
    private final TableColumn<PrescriptionItemRow, String> medicineColumn;
    private final TableColumn<PrescriptionItemRow, String> dosageColumn;
    private final TableColumn<PrescriptionItemRow, String> frequencyColumn;
    private final TableColumn<PrescriptionItemRow, String> durationColumn;
    private final TableColumn<PrescriptionItemRow, Number> prescribedQuantityColumn;
    private final TableColumn<PrescriptionItemRow, Number> remainingQuantityColumn;
    private final TableColumn<PrescriptionItemRow, String> commentColumn;
    private final Button viewQrButton;
    private final Button viewPatientHistoryButton;

    public PrescriptionDetailsViewBinder(Label prescriptionNumberLabel,
                                         Label patientLastNameLabel,
                                         Label patientFirstNameLabel,
                                         Label patientSsnLabel,
                                         Label doctorNameLabel,
                                         Label doctorRppsLabel,
                                         Label issueDateLabel,
                                         Label expirationDateLabel,
                                         TextArea globalCommentArea,
                                         TableView<PrescriptionItemRow> medicationsTableView,
                                         TableColumn<PrescriptionItemRow, String> medicineColumn,
                                         TableColumn<PrescriptionItemRow, String> dosageColumn,
                                         TableColumn<PrescriptionItemRow, String> frequencyColumn,
                                         TableColumn<PrescriptionItemRow, String> durationColumn,
                                         TableColumn<PrescriptionItemRow, Number> prescribedQuantityColumn,
                                         TableColumn<PrescriptionItemRow, Number> remainingQuantityColumn,
                                         TableColumn<PrescriptionItemRow, String> commentColumn,
                                         Button viewQrButton,
                                         Button viewPatientHistoryButton) {
        this.prescriptionNumberLabel = prescriptionNumberLabel;
        this.patientLastNameLabel = patientLastNameLabel;
        this.patientFirstNameLabel = patientFirstNameLabel;
        this.patientSsnLabel = patientSsnLabel;
        this.doctorNameLabel = doctorNameLabel;
        this.doctorRppsLabel = doctorRppsLabel;
        this.issueDateLabel = issueDateLabel;
        this.expirationDateLabel = expirationDateLabel;
        this.globalCommentArea = globalCommentArea;
        this.medicationsTableView = medicationsTableView;
        this.medicineColumn = medicineColumn;
        this.dosageColumn = dosageColumn;
        this.frequencyColumn = frequencyColumn;
        this.durationColumn = durationColumn;
        this.prescribedQuantityColumn = prescribedQuantityColumn;
        this.remainingQuantityColumn = remainingQuantityColumn;
        this.commentColumn = commentColumn;
        this.viewQrButton = viewQrButton;
        this.viewPatientHistoryButton = viewPatientHistoryButton;
    }

    public void configureMedicationTable() {
        medicineColumn.setCellValueFactory(cellData -> cellData.getValue().medicineProperty());
        dosageColumn.setCellValueFactory(cellData -> cellData.getValue().dosageProperty());
        frequencyColumn.setCellValueFactory(cellData -> cellData.getValue().frequencyProperty());
        durationColumn.setCellValueFactory(cellData -> cellData.getValue().durationProperty());
        prescribedQuantityColumn.setCellValueFactory(cellData -> cellData.getValue().prescribedQuantityProperty());
        remainingQuantityColumn.setCellValueFactory(cellData -> cellData.getValue().remainingQuantityProperty());
        commentColumn.setCellValueFactory(cellData -> cellData.getValue().commentProperty());
        medicationsTableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    public void render(Prescription prescription, PrescriptionDisplayData data) {
        prescriptionNumberLabel.setText(PrescriptionDetailsFormatter.safe(prescription.getNumber()));
        patientLastNameLabel.setText(data.patient() == null
                ? "-"
                : PrescriptionDetailsFormatter.safe(data.patient().getLastName()));
        patientFirstNameLabel.setText(data.patient() == null
                ? "-"
                : PrescriptionDetailsFormatter.safe(data.patient().getFirstName()));
        patientSsnLabel.setText(data.patient() == null
                ? PrescriptionDetailsFormatter.safe(prescription.getPatientSsn())
                : PrescriptionDetailsFormatter.safe(data.patient().getSocialSecurityNumber()));
        doctorNameLabel.setText(data.doctor() == null
                ? "-"
                : PrescriptionDetailsFormatter.buildDoctorName(data.doctor()));
        doctorRppsLabel.setText(data.doctor() == null
                ? PrescriptionDetailsFormatter.safe(prescription.getDoctorRpps())
                : PrescriptionDetailsFormatter.safe(data.doctor().getRpps()));
        issueDateLabel.setText(PrescriptionDetailsFormatter.formatDateTime(prescription.getIssueDate()));
        expirationDateLabel.setText(PrescriptionDetailsFormatter.formatDateTime(prescription.getExpirationDate()));
        globalCommentArea.setText(PrescriptionDetailsFormatter.safe(prescription.getGlobalComment()));
        medicationsTableView.setItems(FXCollections.observableArrayList(data.rows()));

        viewQrButton.setDisable(false);
        viewPatientHistoryButton.setDisable(false);
    }

    public void reset() {
        prescriptionNumberLabel.setText("-");
        patientLastNameLabel.setText("-");
        patientFirstNameLabel.setText("-");
        patientSsnLabel.setText("-");
        doctorNameLabel.setText("-");
        doctorRppsLabel.setText("-");
        issueDateLabel.setText("-");
        expirationDateLabel.setText("-");
        globalCommentArea.setText("");
        medicationsTableView.setItems(FXCollections.emptyObservableList());

        viewQrButton.setDisable(true);
        viewPatientHistoryButton.setDisable(true);
    }
}
