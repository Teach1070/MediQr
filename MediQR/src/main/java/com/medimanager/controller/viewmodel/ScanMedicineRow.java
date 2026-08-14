package com.medimanager.controller.viewmodel;

/**
 * Display row used by the scan prescription TableView.
 */
public class ScanMedicineRow {

    private final int itemId;
    private final String medicineName;
    private final String dosage;
    private final String frequency;
    private final String duration;
    private final int prescribedQuantity;
    private final int remainingQuantity;

    public ScanMedicineRow(int itemId, String medicineName, String dosage, String frequency,
                           String duration, int prescribedQuantity, int remainingQuantity) {
        this.itemId = itemId;
        this.medicineName = medicineName;
        this.dosage = dosage;
        this.frequency = frequency;
        this.duration = duration;
        this.prescribedQuantity = prescribedQuantity;
        this.remainingQuantity = remainingQuantity;
    }

    public int getItemId() {
        return itemId;
    }

    public String getMedicineName() {
        return medicineName;
    }

    public String getDosage() {
        return dosage;
    }

    public String getFrequency() {
        return frequency;
    }

    public String getDuration() {
        return duration;
    }

    public int getPrescribedQuantity() {
        return prescribedQuantity;
    }

    public int getRemainingQuantity() {
        return remainingQuantity;
    }
}
