package com.medimanager.repository;

import com.medimanager.model.Prescription;
import com.medimanager.model.PrescriptionStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository responsible for prescription persistence.
 */
public class PrescriptionRepository {

    private final Connection connection;

    /**
     * Creates the repository and reuses the shared database connection.
     */
    public PrescriptionRepository() {
        try {
            this.connection = DatabaseConnection.getInstance().getConnection();
        } catch (SQLException e) {
            throw new RuntimeException("Cannot initialize PrescriptionRepository", e);
        }
    }

    /**
     * Persists a new prescription and returns it with the generated identifier.
     *
     * @param prescription prescription to store
     * @return persisted prescription
     * @throws SQLException if the insert fails
     */
    public Prescription save(Prescription prescription) throws SQLException {
        String sql = "INSERT INTO prescription (number, patient_ssn, doctor_rpps, issue_date, " +
                "expiration_date, status, global_comment, qr_code_data) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            fillStatement(stmt, prescription);
            stmt.executeUpdate();

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    prescription.setId(generatedKeys.getInt(1));
                }
            }
        }

        return prescription;
    }

    /**
     * Updates an existing prescription.
     *
     * @param prescription prescription with updated values
     * @return true if one row was updated
     * @throws SQLException if the update fails
     */
    public boolean update(Prescription prescription) throws SQLException {
        String sql = "UPDATE prescription SET number = ?, patient_ssn = ?, doctor_rpps = ?, issue_date = ?, " +
                "expiration_date = ?, status = ?, global_comment = ?, qr_code_data = ? WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            fillStatement(stmt, prescription);
            stmt.setInt(9, prescription.getId());
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Finds a prescription by its unique number.
     *
     * @param number prescription number
     * @return matching prescription or null
     * @throws SQLException if the query fails
     */
    public Prescription findByNumber(String number) throws SQLException {
        String sql = "SELECT * FROM prescription WHERE number = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, number);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToPrescription(rs);
                }
            }
        }

        return null;
    }

    /**
     * Finds a prescription by its stored QR payload.
     *
     * @param qrCodeData raw QR payload
     * @return matching prescription or null
     * @throws SQLException if the query fails
     */
    public Prescription findByQrCodeData(String qrCodeData) throws SQLException {
        String sql = "SELECT * FROM prescription WHERE qr_code_data = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, qrCodeData);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToPrescription(rs);
                }
            }
        }

        return null;
    }

    /**
     * Finds all prescriptions created for a patient.
     *
     * @param patientSsn patient social security number
     * @return prescriptions ordered by issue date descending
     * @throws SQLException if the query fails
     */
    public List<Prescription> findByPatientSSN(String patientSsn) throws SQLException {
        String sql = "SELECT * FROM prescription WHERE patient_ssn = ? ORDER BY issue_date DESC, id DESC";
        return findManyBySingleParameter(sql, patientSsn);
    }

    /**
     * Finds all prescriptions created by a doctor.
     *
     * @param doctorRpps doctor RPPS
     * @return prescriptions ordered by issue date descending
     * @throws SQLException if the query fails
     */
    public List<Prescription> findByDoctorRpps(String doctorRpps) throws SQLException {
        String sql = "SELECT * FROM prescription WHERE doctor_rpps = ? ORDER BY issue_date DESC, id DESC";
        return findManyBySingleParameter(sql, doctorRpps);
    }

    /**
     * Checks whether the prescription is fully dispensed.
     *
     * @param prescriptionNumber prescription number
     * @return true when the prescription status is DISPENSED
     * @throws SQLException if the query fails
     */
    public boolean isAlreadyDispensed(String prescriptionNumber) throws SQLException {
        String sql = "SELECT status FROM prescription WHERE number = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, prescriptionNumber);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return PrescriptionStatus.DISPENSED.name().equals(rs.getString("status"));
                }
            }
        }

        return false;
    }

    /**
     * Records a pharmacist rejection for the given prescription.
     *
     * @param prescriptionId the prescription identifier
     * @param pharmacistRpps the pharmacist RPPS
     * @param reason         the rejection reason
     * @throws SQLException if the insert fails
     */
    public void rejectPrescription(int prescriptionId, String pharmacistRpps, String reason) throws SQLException {
        String sql = "INSERT INTO prescription_rejection (prescription_id, pharmacist_rpps, reason) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, prescriptionId);
            stmt.setString(2, pharmacistRpps);
            stmt.setString(3, reason);
            stmt.executeUpdate();
        }
    }

    /**
     * Checks whether the prescription has been rejected at least once.
     *
     * @param prescriptionId the prescription identifier
     * @return true if a rejection record exists
     * @throws SQLException if the query fails
     */
    public boolean isRejected(int prescriptionId) throws SQLException {
        String sql = "SELECT 1 FROM prescription_rejection WHERE prescription_id = ? LIMIT 1";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, prescriptionId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    private List<Prescription> findManyBySingleParameter(String sql, String value) throws SQLException {
        List<Prescription> prescriptions = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, value);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    prescriptions.add(mapResultSetToPrescription(rs));
                }
            }
        }

        return prescriptions;
    }

    private void fillStatement(PreparedStatement stmt, Prescription prescription) throws SQLException {
        stmt.setString(1, prescription.getNumber());
        stmt.setString(2, prescription.getPatientSsn());
        stmt.setString(3, prescription.getDoctorRpps());
        stmt.setTimestamp(4, Timestamp.valueOf(prescription.getIssueDate()));
        stmt.setTimestamp(5, Timestamp.valueOf(prescription.getExpirationDate()));
        stmt.setString(6, prescription.getStatus().name());

        if (prescription.getGlobalComment() == null) {
            stmt.setNull(7, Types.VARCHAR);
        } else {
            stmt.setString(7, prescription.getGlobalComment());
        }

        if (prescription.getQrCodeData() == null) {
            stmt.setNull(8, Types.VARCHAR);
        } else {
            stmt.setString(8, prescription.getQrCodeData());
        }
    }

    private Prescription mapResultSetToPrescription(ResultSet rs) throws SQLException {
        Prescription prescription = new Prescription();
        prescription.setId(rs.getInt("id"));
        prescription.setNumber(rs.getString("number"));
        prescription.setPatientSsn(rs.getString("patient_ssn"));
        prescription.setDoctorRpps(rs.getString("doctor_rpps"));
        prescription.setIssueDate(readDateTime(rs, "issue_date"));
        prescription.setExpirationDate(readDateTime(rs, "expiration_date"));
        prescription.setStatus(PrescriptionStatus.valueOf(rs.getString("status")));
        prescription.setGlobalComment(rs.getString("global_comment"));
        prescription.setQrCodeData(rs.getString("qr_code_data"));
        return prescription;
    }

    private LocalDateTime readDateTime(ResultSet rs, String column) throws SQLException {
        Timestamp timestamp = rs.getTimestamp(column);
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }
}
