package com.medimanager.service;

import com.medimanager.model.Prescription;
import com.medimanager.model.PrescriptionItem;
import com.medimanager.model.PrescriptionStatus;
import com.medimanager.repository.DatabaseConnection;
import com.medimanager.repository.PrescriptionItemRepository;
import com.medimanager.repository.PrescriptionRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;

/**
 * Service layer for prescription business logic.
 *
 * This service implements the scope planned for Week 1 / Day 3:
 * complete prescription creation, patient history access, lookup by number,
 * and unique prescription number generation.
 */
public class PrescriptionService {

    private static final Logger LOGGER = Logger.getLogger(PrescriptionService.class.getName());

    private static final String NUMBER_PREFIX = "RX-2026-";
    private static final int NUMBER_MAX = 1_000_000;
    private static final AtomicInteger NUMBER_SEQUENCE =
            new AtomicInteger((int) (System.currentTimeMillis() % NUMBER_MAX));

    private final PrescriptionRepository prescriptionRepository;
    private final PrescriptionItemRepository prescriptionItemRepository;
    private final PatientService patientService;
    private final Connection connection;

    public PrescriptionService() {
        this(new PrescriptionRepository(), new PrescriptionItemRepository(), new PatientService());
    }

    PrescriptionService(PrescriptionRepository prescriptionRepository,
                        PrescriptionItemRepository prescriptionItemRepository,
                        PatientService patientService) {
        try {
            this.prescriptionRepository = prescriptionRepository;
            this.prescriptionItemRepository = prescriptionItemRepository;
            this.patientService = patientService;
            this.connection = DatabaseConnection.getInstance().getConnection();
        } catch (SQLException e) {
            throw new RuntimeException("Cannot initialize PrescriptionService", e);
        }
    }

    /**
     * Creates a prescription and all its linked items as one coherent operation.
     *
     * @param prescription prescription header to create
     * @param items prescription lines to create with it
     * @return persisted prescription with generated id and number
     */
    public Prescription createPrescription(Prescription prescription, List<PrescriptionItem> items) {
        validatePrescriptionCreation(prescription, items);

        boolean previousAutoCommit;
        try {
            previousAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);

            preparePrescriptionForCreation(prescription);

            QRCodeService qrCodeService = new QRCodeService();
            prescription.setQrCodeData(qrCodeService.generateQRCodeData(prescription));

            Prescription savedPrescription = prescriptionRepository.save(prescription);

            for (PrescriptionItem item : items) {
                item.setPrescriptionId(savedPrescription.getId());
                if (item.getDispensedQuantity() < 0) {
                    throw new IllegalArgumentException("Prescription item dispensed quantity cannot be negative");
                }
                prescriptionItemRepository.save(item);
            }

            connection.commit();
            connection.setAutoCommit(previousAutoCommit);
            return savedPrescription;
        } catch (Exception e) {
            rollbackQuietly();
            restoreAutoCommitQuietly();

            if (e instanceof IllegalArgumentException) {
                throw (IllegalArgumentException) e;
            }
            throw new RuntimeException("Failed to create prescription", e);
        }
    }

    /**
     * Returns all prescriptions for one patient.
     *
     * @param patientSsn patient social security number
     * @return patient history ordered by repository query
     */
    public List<Prescription> getPatientHistory(String patientSsn) {
        try {
            return prescriptionRepository.findByPatientSSN(patientSsn);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load patient history", e);
        }
    }

    /**
     * Returns one prescription by its unique number.
     *
     * @param prescriptionNumber unique prescription number
     * @return matching prescription or null
     */
    public Prescription getPrescriptionByNumber(String prescriptionNumber) {
        try {
            return prescriptionRepository.findByNumber(prescriptionNumber);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find prescription by number", e);
        }
    }

    /**
     * Returns one prescription by the exact QR payload stored in database.
     *
     * @param qrCodeData QR payload
     * @return matching prescription or null
     */
    public Prescription getPrescriptionByQrCodeData(String qrCodeData) {
        try {
            return prescriptionRepository.findByQrCodeData(qrCodeData);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find prescription by QR code data", e);
        }
    }

    /**
     * Returns all medicine lines linked to one prescription.
     *
     * @param prescriptionId prescription identifier
     * @return ordered list of prescription items
     */
    public List<PrescriptionItem> getPrescriptionItems(int prescriptionId) {
        try {
            return prescriptionItemRepository.findByPrescriptionId(prescriptionId);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load prescription items", e);
        }
    }

    /**
     * Checks whether the prescription has been rejected by a pharmacist.
     *
     * @param prescriptionId the prescription identifier
     * @return true if a rejection record exists
     */
    public boolean isPrescriptionRejected(int prescriptionId) {
        try {
            return prescriptionRepository.isRejected(prescriptionId);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to check prescription rejection status", e);
        }
    }

    /**
     * Generates a unique number matching the Day 3 plan format.
     *
     * @return unique number in RX-2026-XXXXXX format
     */
    public String generateUniquePrescriptionNumber() {
        for (int attempts = 0; attempts < NUMBER_MAX; attempts++) {
            int rawValue = NUMBER_SEQUENCE.updateAndGet(current -> (current + 1) % NUMBER_MAX);
            String candidate = NUMBER_PREFIX + String.format("%06d", rawValue);

            if (getPrescriptionByNumber(candidate) == null) {
                return candidate;
            }
        }

        throw new IllegalStateException("Unable to generate a unique prescription number");
    }

    private void validatePrescriptionCreation(Prescription prescription, List<PrescriptionItem> items) {
        if (prescription == null) {
            throw new IllegalArgumentException("Prescription is required");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("At least one prescription item is required");
        }
        if (prescription.getPatientSsn() == null || prescription.getPatientSsn().trim().isEmpty()) {
            throw new IllegalArgumentException("Patient SSN is required");
        }
        if (prescription.getDoctorRpps() == null || prescription.getDoctorRpps().trim().isEmpty()) {
            throw new IllegalArgumentException("Doctor RPPS is required");
        }
        if (!patientExistsForCreation(prescription.getPatientSsn())) {
            throw new IllegalArgumentException("Patient does not exist");
        }

        for (PrescriptionItem item : items) {
            validatePrescriptionItem(item);
        }
    }

    private void validatePrescriptionItem(PrescriptionItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Prescription item is required");
        }
        if (item.getMedicineId() == null || item.getMedicineId() <= 0) {
            throw new IllegalArgumentException("Prescription item medicine is required");
        }
        if (item.getPrescribedQuantity() <= 0) {
            throw new IllegalArgumentException("Prescription item prescribed quantity must be positive");
        }
        if (item.getDispensedQuantity() < 0) {
            throw new IllegalArgumentException("Prescription item dispensed quantity cannot be negative");
        }
    }

    private void preparePrescriptionForCreation(Prescription prescription) {
        if (prescription.getNumber() == null || prescription.getNumber().trim().isEmpty()) {
            prescription.setNumber(generateUniquePrescriptionNumber());
        }
        if (prescription.getIssueDate() == null) {
            prescription.setIssueDate(LocalDateTime.now());
        }
        if (prescription.getExpirationDate() == null) {
            prescription.setExpirationDate(prescription.getIssueDate().plusMonths(3));
        }
        if (prescription.getStatus() == null) {
            prescription.setStatus(PrescriptionStatus.ACTIVE);
        }
    }

    private boolean patientExistsForCreation(String patientSsn) {
        if (patientService.patientExists(patientSsn)) {
            return true;
        }

        // Temporary fallback allowed by the Day 3 plan when PatientService is not usable yet.
        String sql = "SELECT 1 FROM patient WHERE social_security_number = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, patientSsn == null ? null : patientSsn.replaceAll("\\s+", ""));

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            return false;
        }
    }

    private void rollbackQuietly() {
        try {
            connection.rollback();
        } catch (SQLException rollbackException) {
            LOGGER.severe("Failed to rollback prescription creation: " + rollbackException.getMessage());
        }
    }

    private void restoreAutoCommitQuietly() {
        try {
            connection.setAutoCommit(true);
        } catch (SQLException autoCommitException) {
            LOGGER.severe("Failed to restore auto-commit: " + autoCommitException.getMessage());
        }
    }
}
