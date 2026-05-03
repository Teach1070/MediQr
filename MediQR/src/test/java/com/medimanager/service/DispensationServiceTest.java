package com.medimanager.service;

import com.medimanager.model.Prescription;
import com.medimanager.model.PrescriptionItem;
import com.medimanager.model.PrescriptionStatus;
import com.medimanager.repository.DatabaseConnection;
import com.medimanager.repository.DatabaseInitializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DispensationServiceTest {

    private DispensationService dispensationService;
    private PrescriptionService prescriptionService;

    @BeforeEach
    void setUp() {
        DatabaseConnection.setTestDatabasePath("data/mediqr_test.db");
        DatabaseInitializer.resetDatabase();
        dispensationService = new DispensationService();
        prescriptionService = new PrescriptionService();
    }

    @Test
    void dispenseRemaining_completesActivePrescriptionAndUpdatesItems() throws Exception {
        dispensationService.dispenseRemaining(
                "ORD-2026-000001",
                "98765432101",
                "Dispensation test"
        );

        Prescription prescription = prescriptionService.getPrescriptionByNumber("ORD-2026-000001");
        List<PrescriptionItem> items = prescriptionService.getPrescriptionItems(prescription.getId());

        assertEquals(PrescriptionStatus.DISPENSED, prescription.getStatus());
        assertTrue(items.stream().allMatch(item -> item.getRemainingQuantity() == 0));
        assertEquals(1, countRows("dispensation", "prescription_id", prescription.getId()));
        assertEquals(2, countRowsForDispensedItems(prescription.getId()));
    }

    @Test
    void dispenseRemaining_rejectsAlreadyDispensedPrescription() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> dispensationService.dispenseRemaining(
                        "ORD-2026-000010",
                        "98765432101",
                        "Should fail"
                )
        );

        assertEquals("Cette prescription a deja ete completement dispensee.", exception.getMessage());
    }

    @Test
    void dispenseItems_supportsPartialDispensationAndUpdatesStatus() throws Exception {
        Prescription prescription = prescriptionService.getPrescriptionByNumber("ORD-2026-000001");
        List<PrescriptionItem> items = prescriptionService.getPrescriptionItems(prescription.getId());

        List<DispensationService.ItemRequest> requests = new ArrayList<>();
        requests.add(new DispensationService.ItemRequest(items.get(0).getId(), 1));

        dispensationService.dispenseItems(
                "ORD-2026-000001",
                "98765432101",
                requests,
                "Dispensation partielle test"
        );

        Prescription updated = prescriptionService.getPrescriptionByNumber("ORD-2026-000001");
        List<PrescriptionItem> updatedItems = prescriptionService.getPrescriptionItems(updated.getId());

        assertEquals(PrescriptionStatus.PARTIALLY_DISPENSED, updated.getStatus());
        assertEquals(items.get(0).getPrescribedQuantity() - 1, updatedItems.get(0).getRemainingQuantity());
        assertTrue(updatedItems.stream().anyMatch(item -> item.getRemainingQuantity() > 0));
        assertEquals(1, countRows("dispensation", "prescription_id", updated.getId()));
        assertEquals(1, countRowsForDispensedItems(updated.getId()));
    }

    private int countRows(String table, String column, int value) throws Exception {
        Connection connection = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = connection.prepareStatement(
                "SELECT COUNT(*) FROM " + table + " WHERE " + column + " = ?")) {
            stmt.setInt(1, value);
            try (ResultSet rs = stmt.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private int countRowsForDispensedItems(int prescriptionId) throws Exception {
        Connection connection = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = connection.prepareStatement(
                "SELECT COUNT(*) FROM dispensation_item di " +
                        "JOIN prescription_item pi ON pi.id = di.prescription_item_id " +
                        "WHERE pi.prescription_id = ?")) {
            stmt.setInt(1, prescriptionId);
            try (ResultSet rs = stmt.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}
