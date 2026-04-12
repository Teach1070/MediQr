package com.medimanager.repository;

import com.medimanager.model.PrescriptionItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository responsible for prescription medicine lines.
 */
public class PrescriptionItemRepository {

    private final Connection connection;

    /**
     * Creates the repository and reuses the shared database connection.
     */
    public PrescriptionItemRepository() {
        try {
            this.connection = DatabaseConnection.getInstance().getConnection();
        } catch (SQLException e) {
            throw new RuntimeException("Cannot initialize PrescriptionItemRepository", e);
        }
    }

    /**
     * Saves one prescription item and returns it with the generated identifier.
     *
     * @param item item to persist
     * @return persisted item
     * @throws SQLException if the insert fails
     */
    public PrescriptionItem save(PrescriptionItem item) throws SQLException {
        String sql = "INSERT INTO prescription_item (prescription_id, medicine_id, dosage_instructions, " +
                "frequency, duration, prescribed_quantity, dispensed_quantity, specific_comment) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            fillStatement(stmt, item);
            stmt.executeUpdate();

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    item.setId(generatedKeys.getInt(1));
                }
            }
        }

        return item;
    }

    /**
     * Updates an existing prescription item.
     *
     * @param item item with updated values
     * @return true if one row was updated
     * @throws SQLException if the update fails
     */
    public boolean update(PrescriptionItem item) throws SQLException {
        String sql = "UPDATE prescription_item SET prescription_id = ?, medicine_id = ?, dosage_instructions = ?, " +
                "frequency = ?, duration = ?, prescribed_quantity = ?, dispensed_quantity = ?, " +
                "specific_comment = ? WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            fillStatement(stmt, item);
            stmt.setInt(9, item.getId());
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Finds one prescription item by its identifier.
     *
     * @param id item identifier
     * @return matching item or null
     * @throws SQLException if query fails
     */
    public PrescriptionItem findById(int id) throws SQLException {
        String sql = "SELECT * FROM prescription_item WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToItem(rs);
                }
            }
        }

        return null;
    }

    /**
     * Deletes a single prescription item.
     *
     * @param id item identifier
     * @return true if one row was deleted
     * @throws SQLException if delete fails
     */
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM prescription_item WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Deletes all items linked to a prescription.
     *
     * @param prescriptionId prescription identifier
     * @return number of deleted rows
     * @throws SQLException if delete fails
     */
    public int deleteByPrescriptionId(int prescriptionId) throws SQLException {
        String sql = "DELETE FROM prescription_item WHERE prescription_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, prescriptionId);
            return stmt.executeUpdate();
        }
    }

    /**
     * Finds all items attached to a prescription.
     *
     * @param prescriptionId prescription identifier
     * @return item list ordered by identifier
     * @throws SQLException if query fails
     */
    public List<PrescriptionItem> findByPrescriptionId(int prescriptionId) throws SQLException {
        List<PrescriptionItem> items = new ArrayList<>();
        String sql = "SELECT * FROM prescription_item WHERE prescription_id = ? ORDER BY id";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, prescriptionId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    items.add(mapResultSetToItem(rs));
                }
            }
        }

        return items;
    }

    private void fillStatement(PreparedStatement stmt, PrescriptionItem item) throws SQLException {
        stmt.setInt(1, item.getPrescriptionId());
        stmt.setInt(2, item.getMedicineId());

        if (item.getDosageInstructions() == null) {
            stmt.setNull(3, Types.VARCHAR);
        } else {
            stmt.setString(3, item.getDosageInstructions());
        }

        if (item.getFrequency() == null) {
            stmt.setNull(4, Types.VARCHAR);
        } else {
            stmt.setString(4, item.getFrequency());
        }

        if (item.getDuration() == null) {
            stmt.setNull(5, Types.VARCHAR);
        } else {
            stmt.setString(5, item.getDuration());
        }

        stmt.setInt(6, item.getPrescribedQuantity());
        stmt.setInt(7, item.getDispensedQuantity());

        if (item.getSpecificComment() == null) {
            stmt.setNull(8, Types.VARCHAR);
        } else {
            stmt.setString(8, item.getSpecificComment());
        }
    }

    private PrescriptionItem mapResultSetToItem(ResultSet rs) throws SQLException {
        PrescriptionItem item = new PrescriptionItem();
        item.setId(rs.getInt("id"));
        item.setPrescriptionId(rs.getInt("prescription_id"));
        item.setMedicineId(rs.getInt("medicine_id"));
        item.setDosageInstructions(rs.getString("dosage_instructions"));
        item.setFrequency(rs.getString("frequency"));
        item.setDuration(rs.getString("duration"));
        item.setPrescribedQuantity(rs.getInt("prescribed_quantity"));
        item.setDispensedQuantity(rs.getInt("dispensed_quantity"));
        item.setSpecificComment(rs.getString("specific_comment"));
        return item;
    }
}
