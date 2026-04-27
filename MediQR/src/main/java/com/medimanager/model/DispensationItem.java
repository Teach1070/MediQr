package com.medimanager.model;

public class DispensationItem {

    private Integer id;
    private Integer dispensationId;
    private Integer prescriptionItemId;
    private int dispensedQuantity;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getDispensationId() {
        return dispensationId;
    }

    public void setDispensationId(Integer dispensationId) {
        this.dispensationId = dispensationId;
    }

    public Integer getPrescriptionItemId() {
        return prescriptionItemId;
    }

    public void setPrescriptionItemId(Integer prescriptionItemId) {
        this.prescriptionItemId = prescriptionItemId;
    }

    public int getDispensedQuantity() {
        return dispensedQuantity;
    }

    public void setDispensedQuantity(int dispensedQuantity) {
        this.dispensedQuantity = dispensedQuantity;
    }
}
