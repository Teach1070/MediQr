package com.medimanager.controller.scanner;

import com.medimanager.controller.viewmodel.ScanDisplayData;
import com.medimanager.controller.viewmodel.ScanMedicineRow;
import com.medimanager.model.Prescription;
import com.medimanager.model.PrescriptionItem;
import com.medimanager.service.DoctorService;
import com.medimanager.service.MedicineService;
import com.medimanager.service.PatientService;
import com.medimanager.service.PrescriptionService;

import java.util.ArrayList;
import java.util.List;

/**
 * Loads the data needed by the scan result screen.
 */
public class ScanPrescriptionDataLoader {

    private final PatientService patientService;
    private final DoctorService doctorService;
    private final PrescriptionService prescriptionService;
    private final MedicineService medicineService;

    public ScanPrescriptionDataLoader(PatientService patientService,
                                      DoctorService doctorService,
                                      PrescriptionService prescriptionService,
                                      MedicineService medicineService) {
        this.patientService = patientService;
        this.doctorService = doctorService;
        this.prescriptionService = prescriptionService;
        this.medicineService = medicineService;
    }

    public ScanDisplayData load(Prescription prescription) {
        List<ScanMedicineRow> rows = new ArrayList<>();
        List<PrescriptionItem> items = prescriptionService.getPrescriptionItems(prescription.getId());
        for (PrescriptionItem item : items) {
            rows.add(new ScanMedicineRow(
                    item.getId(),
                    resolveMedicineName(item),
                    item.getDosageInstructions(),
                    item.getFrequency(),
                    item.getDuration(),
                    item.getPrescribedQuantity(),
                    item.getRemainingQuantity()
            ));
        }

        return new ScanDisplayData(
                patientService.getPatientBySSN(prescription.getPatientSsn()),
                doctorService.getDoctorByRpps(prescription.getDoctorRpps()),
                rows
        );
    }

    private String resolveMedicineName(PrescriptionItem item) {
        var medicine = medicineService.getMedicineById(item.getMedicineId());
        return medicine != null ? medicine.getName() : "Medicament #" + item.getMedicineId();
    }
}
