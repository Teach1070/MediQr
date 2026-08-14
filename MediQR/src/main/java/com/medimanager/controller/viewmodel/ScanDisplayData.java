package com.medimanager.controller.viewmodel;

import com.medimanager.model.Doctor;
import com.medimanager.model.Patient;

import java.util.List;

/**
 * Data loaded in background before refreshing the scan result view.
 */
public record ScanDisplayData(Patient patient, Doctor doctor, List<ScanMedicineRow> rows) {
}
