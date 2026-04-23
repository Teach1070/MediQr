package com.medimanager.service;

import com.medimanager.model.Prescription;
import com.medimanager.model.ValidationResult;
import com.medimanager.repository.AuditRepository;

import java.sql.SQLException;
import java.util.stream.Collectors;

public class AuditService {

    private static final String USER_TYPE_PHARMACIST = "PHARMACIST";
    private final AuditRepository auditRepository;

    public AuditService() {
        this(new AuditRepository());
    }

    AuditService(AuditRepository auditRepository) {
        this.auditRepository = auditRepository;
    }

    public void logPrescriptionValidationOverride(String pharmacistRpps,
                                                  ValidationResult validationResult,
                                                  String justification) {
        Prescription prescription = validationResult.getPrescription();
        String details = "Validation acceptee malgre alertes: " +
                formatAlerts(validationResult) +
                " | justification=" + justification;
        save(pharmacistRpps, "VALIDATION_OVERRIDE", prescription, details);
    }

    public void logPrescriptionValidationRejected(String pharmacistRpps,
                                                  ValidationResult validationResult,
                                                  String reason) {
        Prescription prescription = validationResult.getPrescription();
        String details = "Validation refusee: " +
                formatAlerts(validationResult) +
                " | raison=" + reason;
        save(pharmacistRpps, "VALIDATION_REJECTED", prescription, details);
    }

    private String formatAlerts(ValidationResult validationResult) {
        return validationResult.getAlerts().stream()
                .map(alert -> alert.getCode() + ":" + alert.getSeverity())
                .collect(Collectors.joining(", "));
    }

    private void save(String pharmacistRpps, String action, Prescription prescription, String details) {
        try {
            auditRepository.save(
                    pharmacistRpps,
                    USER_TYPE_PHARMACIST,
                    action,
                    "PRESCRIPTION",
                    prescription == null || prescription.getId() == null ? null : String.valueOf(prescription.getId()),
                    details
            );
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save audit log", e);
        }
    }
}
