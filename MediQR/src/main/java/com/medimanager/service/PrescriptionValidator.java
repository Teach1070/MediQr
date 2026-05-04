package com.medimanager.service;

import com.medimanager.model.Alert;
import com.medimanager.model.AlertSeverity;
import com.medimanager.model.DoctorVerificationStatus;
import com.medimanager.model.Prescription;
import com.medimanager.model.PrescriptionStatus;
import com.medimanager.model.User;
import com.medimanager.model.UserRole;
import com.medimanager.model.ValidationResult;
import com.medimanager.repository.PrescriptionRepository;

import java.sql.SQLException;
import java.time.LocalDateTime;

public class PrescriptionValidator {

    private final DoctorVerificationService doctorVerificationService;
    private final PatientService patientService;
    private final PrescriptionRepository prescriptionRepository;
    private final PrescriptionService prescriptionService;
    private final AuditService auditService;

    public PrescriptionValidator() {
        this(
                new DoctorVerificationService(),
                new PatientService(),
                new PrescriptionRepository(),
                new PrescriptionService(),
                new AuditService()
        );
    }

    PrescriptionValidator(DoctorVerificationService doctorVerificationService,
                          PatientService patientService,
                          PrescriptionRepository prescriptionRepository,
                          PrescriptionService prescriptionService,
                          AuditService auditService) {
        this.doctorVerificationService = doctorVerificationService;
        this.patientService = patientService;
        this.prescriptionRepository = prescriptionRepository;
        this.prescriptionService = prescriptionService;
        this.auditService = auditService;
    }

    public ValidationResult validateForDispensation(String prescriptionNumber) {
        Prescription prescription = prescriptionService.getPrescriptionByNumber(prescriptionNumber);
        if (prescription == null) {
            throw new IllegalArgumentException("Prescription not found");
        }
        return validateForDispensation(prescription);
    }

    public ValidationResult validateForDispensation(Prescription prescription) {
        if (prescription == null) {
            throw new IllegalArgumentException("Prescription is required");
        }

        ValidationResult result = new ValidationResult(prescription);
        validateDoctor(prescription, result);
        validateExpiration(prescription, result);
        validateDispensationStatus(prescription, result);
        validatePatient(prescription, result);
        validateRejection(prescription, result);
        return result;
    }

    public void acceptDespiteAlerts(ValidationResult validationResult,
                                    String pharmacistRpps,
                                    String justification) {
        if (validationResult == null) {
            throw new IllegalArgumentException("Validation result is required");
        }
        if (!validationResult.hasAlerts()) {
            throw new IllegalArgumentException("No alerts to override");
        }
        if (justification == null || justification.trim().isEmpty()) {
            throw new IllegalArgumentException("Justification is required");
        }

        String cleanedJustification = justification.trim();
        validationResult.markAcceptedDespiteAlerts(cleanedJustification);
        auditService.logPrescriptionValidationOverride(resolvePharmacistUserId(pharmacistRpps), validationResult, cleanedJustification);
    }

    public void rejectDispensation(ValidationResult validationResult,
                                   String pharmacistRpps,
                                   String reason) {
        if (validationResult == null) {
            throw new IllegalArgumentException("Validation result is required");
        }

        String cleanedReason = (reason == null || reason.trim().isEmpty())
                ? "Refus pharmacien sans justification complementaire"
                : reason.trim();

        String resolvedPharmacistId = resolvePharmacistUserId(pharmacistRpps);
        auditService.logPrescriptionValidationRejected(resolvedPharmacistId, validationResult, cleanedReason);

        // Persist the rejection so it is visible on subsequent scans
        Prescription prescription = validationResult.getPrescription();
        if (prescription != null && prescription.getId() != null) {
            try {
                prescriptionRepository.rejectPrescription(prescription.getId(), resolvedPharmacistId, cleanedReason);
            } catch (SQLException e) {
                throw new RuntimeException("Failed to persist prescription rejection", e);
            }
        }
    }

    private void validateDoctor(Prescription prescription, ValidationResult result) {
        DoctorVerificationStatus status = doctorVerificationService.verifyDoctor(prescription.getDoctorRpps());
        switch (status) {
            case VALID -> {
            }
            case INACTIVE -> result.addAlert(new Alert(
                    "DOCTOR_INACTIVE",
                    AlertSeverity.CRITICAL,
                    "Le medecin est connu mais inactif."
            ));
            case SUSPICIOUS -> result.addAlert(new Alert(
                    "DOCTOR_SUSPICIOUS",
                    AlertSeverity.CRITICAL,
                    "Le RPPS du medecin est marque comme suspect."
            ));
            case UNKNOWN -> result.addAlert(new Alert(
                    "DOCTOR_UNKNOWN",
                    AlertSeverity.CRITICAL,
                    "Le RPPS du medecin est invalide ou introuvable."
            ));
        }
    }

    private void validateExpiration(Prescription prescription, ValidationResult result) {
        if (prescription.getStatus() == PrescriptionStatus.EXPIRED
                || prescription.getExpirationDate() == null
                || prescription.getExpirationDate().isBefore(LocalDateTime.now())) {
            result.addAlert(new Alert(
                    "PRESCRIPTION_EXPIRED",
                    AlertSeverity.CRITICAL,
                    "La prescription est expiree."
            ));
        }
    }

    private void validateDispensationStatus(Prescription prescription, ValidationResult result) {
        boolean alreadyDispensed = prescription.getStatus() == PrescriptionStatus.DISPENSED;
        if (!alreadyDispensed && prescription.getNumber() != null) {
            try {
                alreadyDispensed = prescriptionRepository.isAlreadyDispensed(prescription.getNumber());
            } catch (SQLException e) {
                throw new RuntimeException("Failed to validate dispensation status", e);
            }
        }

        if (alreadyDispensed) {
            result.addAlert(new Alert(
                    "PRESCRIPTION_ALREADY_DISPENSED",
                    AlertSeverity.CRITICAL,
                    "La prescription a deja ete completement dispensee."
            ));
        }
    }

    private void validatePatient(Prescription prescription, ValidationResult result) {
        if (!patientService.patientExists(prescription.getPatientSsn())) {
            result.addAlert(new Alert(
                    "PATIENT_UNKNOWN",
                    AlertSeverity.CRITICAL,
                    "Le patient reference n'existe pas."
            ));
        }
    }

    private void validateRejection(Prescription prescription, ValidationResult result) {
        if (prescription.getId() == null) {
            return;
        }
        try {
            if (prescriptionRepository.isRejected(prescription.getId())) {
                result.addAlert(new Alert(
                        "PRESCRIPTION_REFUSED",
                        AlertSeverity.CRITICAL,
                        "Cette prescription a deja ete refusee par un pharmacien."
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to check prescription rejection status", e);
        }
    }

    private String resolvePharmacistUserId(String pharmacistRpps) {
        if (pharmacistRpps != null && !pharmacistRpps.isBlank()) {
            return pharmacistRpps.trim();
        }

        return SessionManager.getInstance().getCurrentUser()
                .filter(user -> user.hasRole(UserRole.PHARMACIST))
                .map(User::getId)
                .orElseThrow(() -> new IllegalStateException(
                        "Aucun pharmacien connecte n'est disponible pour journaliser la validation."
                ));
    }
}
