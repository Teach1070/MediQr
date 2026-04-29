package com.medimanager.service;

import com.medimanager.model.AuditLog;
import com.medimanager.model.Patient;
import com.medimanager.model.Prescription;
import com.medimanager.model.ValidationResult;
import com.medimanager.repository.AuditRepository;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;
import java.util.logging.Logger;

/**
 * Service responsible for logging all significant actions in the system.
 * <p>
 * The audit log is critical for security, legal compliance and traceability.
 * Write operations are performed asynchronously so that logging never blocks
 * the main application flow.
 *
 * @author Adem
 * @version 1.0
 */
public class AuditService {

    private static final Logger LOGGER = Logger.getLogger(AuditService.class.getName());

    private static final String USER_TYPE_PHARMACIST = "PHARMACIST";
    private static final String USER_TYPE_DOCTOR = "DOCTOR";
    private static final String USER_TYPE_SYSTEM = "SYSTEM";

    private static final String ACTION_PATIENT_CREATED = "PATIENT_CREATED";
    private static final String ACTION_PATIENT_UPDATED = "PATIENT_UPDATED";
    private static final String ACTION_PATIENT_DELETED = "PATIENT_DELETED";
    private static final String ACTION_PRESCRIPTION_VIEWED = "PRESCRIPTION_VIEWED";
    private static final String ACTION_LOGIN = "LOGIN";
    private static final String ACTION_LOGOUT = "LOGOUT";
    private static final String ACTION_QR_GENERATED = "QR_GENERATED";
    private static final String ACTION_QR_SCANNED = "QR_SCANNED";
    private static final String ACTION_VALIDATION_OVERRIDE = "VALIDATION_OVERRIDE";
    private static final String ACTION_VALIDATION_REJECTED = "VALIDATION_REJECTED";
    private static final String ACTION_DISPENSATION_CREATED = "DISPENSATION_CREATED";

    private static final String ENTITY_PATIENT = "PATIENT";
    private static final String ENTITY_PRESCRIPTION = "PRESCRIPTION";

    private final AuditRepository auditRepository;
    private final ExecutorService executor;

    /**
     * Default constructor.
     */
    public AuditService() {
        this(new AuditRepository(), null);
    }

    /**
     * Constructor with dependency injection, used for testing.
     *
     * @param auditRepository the repository to persist audit logs
     */
    AuditService(AuditRepository auditRepository) {
        this(auditRepository, null);
    }

    /**
     * Full constructor with dependency injection, used for testing.
     *
     * @param auditRepository the repository to persist audit logs
     * @param executor        the executor to use for asynchronous writes;
     *                        if {@code null} a default single-thread executor is created.
     *                        Pass {@code Runnable::run} for synchronous execution in tests.
     */
    AuditService(AuditRepository auditRepository, ExecutorService executor) {
        this.auditRepository = auditRepository;
        if (executor != null) {
            this.executor = executor;
        } else {
            this.executor = Executors.newSingleThreadExecutor(r -> {
                Thread t = new Thread(r, "audit-log-writer");
                t.setDaemon(true);
                return t;
            });
        }
    }

    /**
     * Logs that a patient was created.
     *
     * @param userId  the user who created the patient
     * @param patient the created patient
     */
    public void logPatientCreated(String userId, Patient patient) {
        if (patient == null) {
            return;
        }
        String details = "Patient created: " + patient.getFullName();
        submit(userId, USER_TYPE_DOCTOR, ACTION_PATIENT_CREATED,
                ENTITY_PATIENT, patient.getSocialSecurityNumber(), details);
    }

    /**
     * Logs that a patient was updated.
     *
     * @param userId  the user who updated the patient
     * @param patient the updated patient
     */
    public void logPatientUpdated(String userId, Patient patient) {
        if (patient == null) {
            return;
        }
        String details = "Patient updated: " + patient.getFullName();
        submit(userId, USER_TYPE_DOCTOR, ACTION_PATIENT_UPDATED,
                ENTITY_PATIENT, patient.getSocialSecurityNumber(), details);
    }

    /**
     * Logs that a patient was deleted.
     *
     * @param userId the user who deleted the patient
     * @param ssn    the social security number of the deleted patient
     */
    public void logPatientDeleted(String userId, String ssn) {
        if (ssn == null || ssn.isBlank()) {
            return;
        }
        String details = "Patient deleted: " + ssn;
        submit(userId, USER_TYPE_DOCTOR, ACTION_PATIENT_DELETED,
                ENTITY_PATIENT, ssn, details);
    }

    /**
     * Logs that a prescription was viewed.
     *
     * @param userId       the user who viewed the prescription
     * @param prescription the viewed prescription
     */
    public void logPrescriptionViewed(String userId, Prescription prescription) {
        if (prescription == null) {
            return;
        }
        String details = "Prescription viewed: " + prescription.getNumber();
        submit(userId, USER_TYPE_PHARMACIST, ACTION_PRESCRIPTION_VIEWED,
                ENTITY_PRESCRIPTION, prescription.getNumber(), details);
    }

    /**
     * Logs a user login event.
     *
     * @param userId   the user who logged in
     * @param userType the type of user (e.g. DOCTOR, PHARMACIST)
     */
    public void logLogin(String userId, String userType) {
        if (userId == null || userId.isBlank()) {
            return;
        }
        String details = "User logged in: " + userId;
        submit(userId, userType, ACTION_LOGIN, "SESSION", userId, details);
    }

    /**
     * Logs a user logout event.
     *
     * @param userId   the user who logged out
     * @param userType the type of user (e.g. DOCTOR, PHARMACIST)
     */
    public void logLogout(String userId, String userType) {
        if (userId == null || userId.isBlank()) {
            return;
        }
        String details = "User logged out: " + userId;
        submit(userId, userType, ACTION_LOGOUT, "SESSION", userId, details);
    }

    /**
     * Logs that a QR code was generated for a prescription.
     *
     * @param userId       the user who generated the QR code
     * @param prescription the prescription for which the QR was generated
     */
    public void logQrCodeGenerated(String userId, Prescription prescription) {
        if (prescription == null || prescription.getNumber() == null) {
            return;
        }
        String details = "QR generated for prescription: " + prescription.getNumber();
        submit(userId, USER_TYPE_DOCTOR, ACTION_QR_GENERATED,
                ENTITY_PRESCRIPTION, prescription.getNumber(), details);
    }

    /**
     * Logs that a QR code was scanned.
     *
     * @param userId             the user who performed the scan
     * @param prescriptionNumber the prescription number read from the QR code
     * @param success            whether the scan and lookup succeeded
     */
    public void logQrCodeScanned(String userId, String prescriptionNumber, boolean success) {
        if (prescriptionNumber == null || prescriptionNumber.isBlank()) {
            return;
        }
        String details = "QR scanned: " + prescriptionNumber + " | success=" + success;
        submit(userId, USER_TYPE_PHARMACIST, ACTION_QR_SCANNED,
                ENTITY_PRESCRIPTION, prescriptionNumber, details);
    }

    /**
     * Logs that a pharmacist accepted a prescription despite alerts.
     *
     * @param pharmacistRpps   the RPPS of the pharmacist
     * @param validationResult the validation result containing alerts
     * @param justification    the pharmacist's justification
     */
    public void logPrescriptionValidationOverride(String pharmacistRpps,
                                                  ValidationResult validationResult,
                                                  String justification) {
        Prescription prescription = validationResult.getPrescription();
        String details = "Validation accepted despite alerts: " +
                formatAlerts(validationResult) +
                " | justification=" + justification;
        submit(pharmacistRpps, USER_TYPE_PHARMACIST, ACTION_VALIDATION_OVERRIDE,
                ENTITY_PRESCRIPTION,
                prescription == null || prescription.getId() == null ? null : String.valueOf(prescription.getId()),
                details);
    }

    /**
     * Logs that a pharmacist rejected a prescription.
     *
     * @param pharmacistRpps   the RPPS of the pharmacist
     * @param validationResult the validation result containing alerts
     * @param reason           the rejection reason
     */
    public void logPrescriptionValidationRejected(String pharmacistRpps,
                                                  ValidationResult validationResult,
                                                  String reason) {
        Prescription prescription = validationResult.getPrescription();
        String details = "Validation rejected: " +
                formatAlerts(validationResult) +
                " | reason=" + reason;
        submit(pharmacistRpps, USER_TYPE_PHARMACIST, ACTION_VALIDATION_REJECTED,
                ENTITY_PRESCRIPTION,
                prescription == null || prescription.getId() == null ? null : String.valueOf(prescription.getId()),
                details);
    }

    public void logDispensationCreated(String pharmacistRpps,
                                       Prescription prescription,
                                       String details) {
        if (prescription == null || prescription.getNumber() == null) {
            return;
        }
        String finalDetails = details == null || details.isBlank()
                ? "Dispensation created for prescription: " + prescription.getNumber()
                : details;
        submit(pharmacistRpps, USER_TYPE_PHARMACIST, ACTION_DISPENSATION_CREATED,
                ENTITY_PRESCRIPTION, prescription.getNumber(), finalDetails);
    }

    /**
     * Retrieves the most recent audit log entries.
     *
     * @param limit maximum number of entries to retrieve
     * @return list of recent audit logs (empty list if an error occurs)
     */
    public List<AuditLog> getRecentAuditLogs(int limit) {
        try {
            return auditRepository.findRecent(limit);
        } catch (SQLException e) {
            LOGGER.severe("Failed to load audit logs: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Gracefully shuts down the asynchronous executor.
     * Should be called on application exit to ensure pending audit logs are written.
     */
    public void shutdown() {
        executor.shutdown();
    }

    private void submit(String userId, String userType, String action,
                        String entityType, String entityId, String details) {
        executor.submit(() -> {
            try {
                auditRepository.save(userId, userType, action, entityType, entityId, details);
            } catch (SQLException e) {
                // Audit failures must never break the main application flow.
                // In production this would be sent to a secondary logger.
                LOGGER.severe("Audit log failure: " + e.getMessage());
            }
        });
    }

    private String formatAlerts(ValidationResult validationResult) {
        return validationResult.getAlerts().stream()
                .map(alert -> alert.getCode() + ":" + alert.getSeverity())
                .collect(Collectors.joining(", "));
    }
}
