package com.medimanager.dto;

import com.medimanager.model.Doctor;
import com.medimanager.model.Patient;

import java.util.List;

/**
 * Loaded data needed to render the prescription details view.
 */
public record PrescriptionDisplayData(Patient patient, Doctor doctor, List<PrescriptionItemRow> rows) {
}
