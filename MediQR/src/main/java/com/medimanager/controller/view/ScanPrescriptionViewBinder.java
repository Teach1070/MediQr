package com.medimanager.controller.view;

import com.medimanager.controller.util.PrescriptionStatusFormatter;
import com.medimanager.controller.viewmodel.ScanDisplayData;
import com.medimanager.controller.viewmodel.ScanMedicineRow;
import com.medimanager.model.Prescription;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.ObservableList;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;

/**
 * Binds loaded scan data to the JavaFX controls owned by ScanController.
 */
public class ScanPrescriptionViewBinder {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter BIRTH_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final VBox resultContainer;
    private final Label prescriptionNumberLabel;
    private final Label issueDateLabel;
    private final Label expirationDateLabel;
    private final Label prescriptionStatusLabel;
    private final Label patientNameLabel;
    private final Label patientSsnLabel;
    private final Label patientBirthDateLabel;
    private final Label doctorNameLabel;
    private final Label doctorRppsLabel;
    private final Label doctorSpecialtyLabel;
    private final Label globalCommentLabel;
    private final Label rejectionWarningLabel;
    private final TableColumn<ScanMedicineRow, String> medicineNameColumn;
    private final TableColumn<ScanMedicineRow, String> dosageColumn;
    private final TableColumn<ScanMedicineRow, String> frequencyColumn;
    private final TableColumn<ScanMedicineRow, String> durationColumn;
    private final TableColumn<ScanMedicineRow, Number> prescribedColumn;
    private final TableColumn<ScanMedicineRow, Number> remainingColumn;
    private final ObservableList<ScanMedicineRow> medicineRows;

    public ScanPrescriptionViewBinder(VBox resultContainer,
                                      Label prescriptionNumberLabel,
                                      Label issueDateLabel,
                                      Label expirationDateLabel,
                                      Label prescriptionStatusLabel,
                                      Label patientNameLabel,
                                      Label patientSsnLabel,
                                      Label patientBirthDateLabel,
                                      Label doctorNameLabel,
                                      Label doctorRppsLabel,
                                      Label doctorSpecialtyLabel,
                                      Label globalCommentLabel,
                                      Label rejectionWarningLabel,
                                      TableView<ScanMedicineRow> medicinesTableView,
                                      TableColumn<ScanMedicineRow, String> medicineNameColumn,
                                      TableColumn<ScanMedicineRow, String> dosageColumn,
                                      TableColumn<ScanMedicineRow, String> frequencyColumn,
                                      TableColumn<ScanMedicineRow, String> durationColumn,
                                      TableColumn<ScanMedicineRow, Number> prescribedColumn,
                                      TableColumn<ScanMedicineRow, Number> remainingColumn,
                                      ObservableList<ScanMedicineRow> medicineRows) {
        this.resultContainer = resultContainer;
        this.prescriptionNumberLabel = prescriptionNumberLabel;
        this.issueDateLabel = issueDateLabel;
        this.expirationDateLabel = expirationDateLabel;
        this.prescriptionStatusLabel = prescriptionStatusLabel;
        this.patientNameLabel = patientNameLabel;
        this.patientSsnLabel = patientSsnLabel;
        this.patientBirthDateLabel = patientBirthDateLabel;
        this.doctorNameLabel = doctorNameLabel;
        this.doctorRppsLabel = doctorRppsLabel;
        this.doctorSpecialtyLabel = doctorSpecialtyLabel;
        this.globalCommentLabel = globalCommentLabel;
        this.rejectionWarningLabel = rejectionWarningLabel;
        this.medicineNameColumn = medicineNameColumn;
        this.dosageColumn = dosageColumn;
        this.frequencyColumn = frequencyColumn;
        this.durationColumn = durationColumn;
        this.prescribedColumn = prescribedColumn;
        this.remainingColumn = remainingColumn;
        this.medicineRows = medicineRows;
        medicinesTableView.setItems(medicineRows);
    }

    public void setupTableColumns() {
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

    public void render(Prescription prescription, ScanDisplayData data, boolean isRejected) {
        resultContainer.setVisible(true);
        rejectionWarningLabel.setVisible(isRejected);
        rejectionWarningLabel.setManaged(isRejected);

        prescriptionNumberLabel.setText(prescription.getNumber());
        issueDateLabel.setText(prescription.getIssueDate() != null
                ? prescription.getIssueDate().format(DATE_FORMATTER)
                : "-");
        expirationDateLabel.setText(prescription.getExpirationDate() != null
                ? prescription.getExpirationDate().format(DATE_FORMATTER)
                : "-");
        prescriptionStatusLabel.setText(PrescriptionStatusFormatter.format(prescription.getStatus().name()));
        prescriptionStatusLabel.setStyle(PrescriptionStatusFormatter.style(prescription.getStatus().name()));
        globalCommentLabel.setText(prescription.getGlobalComment() != null ? prescription.getGlobalComment() : "");
        globalCommentLabel.setVisible(prescription.getGlobalComment() != null
                && !prescription.getGlobalComment().isBlank());

        renderPatient(prescription, data);
        renderDoctor(prescription, data);
        medicineRows.setAll(data.rows());
    }

    public void clearResult() {
        resultContainer.setVisible(false);
        medicineRows.clear();
    }

    public void showRejectionWarning(boolean visible) {
        rejectionWarningLabel.setVisible(visible);
        rejectionWarningLabel.setManaged(visible);
    }

    private void renderPatient(Prescription prescription, ScanDisplayData data) {
        if (data.patient() == null) {
            patientNameLabel.setText("Patient inconnu");
            patientSsnLabel.setText("SSN : " + prescription.getPatientSsn());
            patientBirthDateLabel.setText("");
            return;
        }

        patientNameLabel.setText(data.patient().getFullName());
        patientSsnLabel.setText("SSN : " + data.patient().getSocialSecurityNumber());
        patientBirthDateLabel.setText("Ne(e) le : " + (data.patient().getBirthDate() != null
                ? data.patient().getBirthDate().format(BIRTH_FORMATTER)
                : "-"));
    }

    private void renderDoctor(Prescription prescription, ScanDisplayData data) {
        if (data.doctor() == null) {
            doctorNameLabel.setText("Medecin inconnu");
            doctorRppsLabel.setText("RPPS : " + prescription.getDoctorRpps());
            doctorSpecialtyLabel.setText("");
            return;
        }

        doctorNameLabel.setText("Dr. " + data.doctor().getFirstName() + " " + data.doctor().getLastName());
        doctorRppsLabel.setText("RPPS : " + data.doctor().getRpps());
        doctorSpecialtyLabel.setText(data.doctor().getSpecialty() != null ? data.doctor().getSpecialty() : "");
    }
}
