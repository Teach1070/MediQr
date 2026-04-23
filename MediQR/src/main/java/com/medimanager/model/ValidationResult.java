package com.medimanager.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ValidationResult {

    private final Prescription prescription;
    private final List<Alert> alerts = new ArrayList<>();
    private boolean acceptedDespiteAlerts;
    private String overrideJustification;

    public ValidationResult(Prescription prescription) {
        this.prescription = prescription;
    }

    public Prescription getPrescription() {
        return prescription;
    }

    public List<Alert> getAlerts() {
        return Collections.unmodifiableList(alerts);
    }

    public void addAlert(Alert alert) {
        if (alert != null) {
            alerts.add(alert);
        }
    }

    public boolean hasAlerts() {
        return !alerts.isEmpty();
    }

    public boolean hasCriticalAlerts() {
        return alerts.stream().anyMatch(alert -> alert.getSeverity() == AlertSeverity.CRITICAL);
    }

    public boolean isAcceptedDespiteAlerts() {
        return acceptedDespiteAlerts;
    }

    public void markAcceptedDespiteAlerts(String justification) {
        this.acceptedDespiteAlerts = true;
        this.overrideJustification = justification;
    }

    public String getOverrideJustification() {
        return overrideJustification;
    }
}
