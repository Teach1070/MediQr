package com.medimanager.service;

import com.medimanager.model.Dispensation;
import com.medimanager.model.DispensationItem;
import com.medimanager.model.DispensationType;
import com.medimanager.model.Prescription;
import com.medimanager.model.PrescriptionItem;
import com.medimanager.model.PrescriptionStatus;
import com.medimanager.repository.DatabaseConnection;
import com.medimanager.repository.DispensationItemRepository;
import com.medimanager.repository.DispensationRepository;
import com.medimanager.repository.PrescriptionItemRepository;
import com.medimanager.repository.PrescriptionRepository;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class DispensationService {

    private final DispensationRepository dispensationRepository;
    private final DispensationItemRepository dispensationItemRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final PrescriptionItemRepository prescriptionItemRepository;
    private final PrescriptionService prescriptionService;
    private final Connection connection;

    public DispensationService() {
        this(new DispensationRepository(),
                new DispensationItemRepository(),
                new PrescriptionRepository(),
                new PrescriptionItemRepository(),
                new PrescriptionService());
    }

    DispensationService(DispensationRepository dispensationRepository,
                        DispensationItemRepository dispensationItemRepository,
                        PrescriptionRepository prescriptionRepository,
                        PrescriptionItemRepository prescriptionItemRepository,
                        PrescriptionService prescriptionService) {
        try {
            this.dispensationRepository = dispensationRepository;
            this.dispensationItemRepository = dispensationItemRepository;
            this.prescriptionRepository = prescriptionRepository;
            this.prescriptionItemRepository = prescriptionItemRepository;
            this.prescriptionService = prescriptionService;
            this.connection = DatabaseConnection.getInstance().getConnection();
        } catch (SQLException e) {
            throw new RuntimeException("Cannot initialize DispensationService", e);
        }
    }

    public Dispensation dispenseRemaining(String prescriptionNumber,
                                          String pharmacistRpps,
                                          String comment) {
        if (prescriptionNumber == null || prescriptionNumber.isBlank()) {
            throw new IllegalArgumentException("Le numero de prescription est obligatoire.");
        }
        if (pharmacistRpps == null || pharmacistRpps.isBlank()) {
            throw new IllegalArgumentException("Le pharmacien connecte est obligatoire.");
        }

        Prescription prescription = prescriptionService.getPrescriptionByNumber(prescriptionNumber);
        if (prescription == null) {
            throw new IllegalArgumentException("Prescription introuvable.");
        }
        if (prescription.getStatus() == PrescriptionStatus.DISPENSED) {
            throw new IllegalArgumentException("Cette prescription a deja ete completement dispensee.");
        }

        List<PrescriptionItem> items = prescriptionService.getPrescriptionItems(prescription.getId());
        if (items.isEmpty()) {
            throw new IllegalArgumentException("Aucun medicament a dispenser pour cette prescription.");
        }

        List<PrescriptionItem> remainingItems = items.stream()
                .filter(item -> item.getRemainingQuantity() > 0)
                .toList();
        if (remainingItems.isEmpty()) {
            throw new IllegalArgumentException("Il ne reste aucun medicament a dispenser.");
        }

        boolean previousAutoCommit;
        try {
            previousAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);

            Dispensation dispensation = new Dispensation();
            dispensation.setPrescriptionId(prescription.getId());
            dispensation.setPharmacistRpps(pharmacistRpps.trim());
            dispensation.setDispensationDate(LocalDateTime.now());
            dispensation.setType(DispensationType.COMPLETE);
            dispensation.setComment(comment == null || comment.isBlank()
                    ? "Dispensation effectuee depuis le module scan/validation"
                    : comment.trim());
            dispensationRepository.save(dispensation);

            for (PrescriptionItem item : remainingItems) {
                int remainingQuantity = item.getRemainingQuantity();
                item.setDispensedQuantity(item.getDispensedQuantity() + remainingQuantity);
                prescriptionItemRepository.update(item);

                DispensationItem dispensationItem = new DispensationItem();
                dispensationItem.setDispensationId(dispensation.getId());
                dispensationItem.setPrescriptionItemId(item.getId());
                dispensationItem.setDispensedQuantity(remainingQuantity);
                dispensationItemRepository.save(dispensationItem);
            }

            prescription.setStatus(PrescriptionStatus.DISPENSED);
            prescriptionRepository.update(prescription);

            connection.commit();
            connection.setAutoCommit(previousAutoCommit);
            return dispensation;
        } catch (Exception e) {
            rollbackQuietly();
            restoreAutoCommitQuietly();
            if (e instanceof IllegalArgumentException illegalArgumentException) {
                throw illegalArgumentException;
            }
            throw new RuntimeException("Echec de la dispensation", e);
        }
    }

    private void rollbackQuietly() {
        try {
            connection.rollback();
        } catch (SQLException ignored) {
        }
    }

    private void restoreAutoCommitQuietly() {
        try {
            connection.setAutoCommit(true);
        } catch (SQLException ignored) {
        }
    }
}
