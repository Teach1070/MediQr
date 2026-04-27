package com.medimanager.model;

import java.time.LocalDateTime;

public class Dispensation {

    private Integer id;
    private Integer prescriptionId;
    private String pharmacistRpps;
    private LocalDateTime dispensationDate;
    private DispensationType type;
    private String comment;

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

    public String getPharmacistRpps() {
        return pharmacistRpps;
    }

    public void setPharmacistRpps(String pharmacistRpps) {
        this.pharmacistRpps = pharmacistRpps;
    }

    public LocalDateTime getDispensationDate() {
        return dispensationDate;
    }

    public void setDispensationDate(LocalDateTime dispensationDate) {
        this.dispensationDate = dispensationDate;
    }

    public DispensationType getType() {
        return type;
    }

    public void setType(DispensationType type) {
        this.type = type;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
