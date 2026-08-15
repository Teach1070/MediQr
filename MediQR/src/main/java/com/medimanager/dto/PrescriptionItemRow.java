package com.medimanager.dto;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;

/**
 * Row displayed in the prescription details medication table.
 */
public final class PrescriptionItemRow {

    private final SimpleStringProperty medicine;
    private final SimpleStringProperty dosage;
    private final SimpleStringProperty frequency;
    private final SimpleStringProperty duration;
    private final SimpleIntegerProperty prescribedQuantity;
    private final SimpleIntegerProperty remainingQuantity;
    private final SimpleStringProperty comment;

    public PrescriptionItemRow(String medicine,
                               String dosage,
                               String frequency,
                               String duration,
                               int prescribedQuantity,
                               int remainingQuantity,
                               String comment) {
        this.medicine = new SimpleStringProperty(medicine);
        this.dosage = new SimpleStringProperty(dosage);
        this.frequency = new SimpleStringProperty(frequency);
        this.duration = new SimpleStringProperty(duration);
        this.prescribedQuantity = new SimpleIntegerProperty(prescribedQuantity);
        this.remainingQuantity = new SimpleIntegerProperty(remainingQuantity);
        this.comment = new SimpleStringProperty(comment);
    }

    public SimpleStringProperty medicineProperty() {
        return medicine;
    }

    public SimpleStringProperty dosageProperty() {
        return dosage;
    }

    public SimpleStringProperty frequencyProperty() {
        return frequency;
    }

    public SimpleStringProperty durationProperty() {
        return duration;
    }

    public SimpleIntegerProperty prescribedQuantityProperty() {
        return prescribedQuantity;
    }

    public SimpleIntegerProperty remainingQuantityProperty() {
        return remainingQuantity;
    }

    public SimpleStringProperty commentProperty() {
        return comment;
    }
}
