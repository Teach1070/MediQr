package com.medimanager.model;

/**
 * Represents one medicine line inside a prescription.
 */
public class PrescriptionItem {

    private Integer id;
    private Integer prescriptionId;
    private Integer medicineId;
    private String dosageInstructions;
    private String frequency;
    private String duration;
    private int prescribedQuantity;
    private int dispensedQuantity;
    private String specificComment;

    public PrescriptionItem() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getPrescriptionId() {
        return prescriptionId;
    }

    public void setPrescriptionId(Integer prescriptionId) {
        this.prescriptionId = prescriptionId;
    }

    public Integer getMedicineId() {
        return medicineId;
    }

    public void setMedicineId(Integer medicineId) {
        this.medicineId = medicineId;
    }

    public String getDosageInstructions() {
        return dosageInstructions;
    }

    public void setDosageInstructions(String dosageInstructions) {
        this.dosageInstructions = dosageInstructions;
    }

    public String getFrequency() {
        return frequency;
    }

    public void setFrequency(String frequency) {
        this.frequency = frequency;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public int getPrescribedQuantity() {
        return prescribedQuantity;
    }

    public void setPrescribedQuantity(int prescribedQuantity) {
        this.prescribedQuantity = prescribedQuantity;
    }

    public int getDispensedQuantity() {
        return dispensedQuantity;
    }

    public void setDispensedQuantity(int dispensedQuantity) {
        this.dispensedQuantity = dispensedQuantity;
    }

    public String getSpecificComment() {
        return specificComment;
    }

    public void setSpecificComment(String specificComment) {
        this.specificComment = specificComment;
    }

    public int getRemainingQuantity() {
        return prescribedQuantity - dispensedQuantity;
    }
}
