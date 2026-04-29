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

    public static class ItemRequest {
        public final int prescriptionItemId;
        public final int quantity;

        public ItemRequest(int prescriptionItemId, int quantity) {
            this.prescriptionItemId = prescriptionItemId;
            this.quantity = quantity;
        }
    }

    public Dispensation dispenseItems(String prescriptionNumber,
                                      String pharmacistRpps,
                                      List<ItemRequest> requests,
                                      String comment) {
        if (prescriptionNumber == null || prescriptionNumber.isBlank()) {
            throw new IllegalArgumentException("Le numero de prescription est obligatoire.");
        }
        if (pharmacistRpps == null || pharmacistRpps.isBlank()) {
            throw new IllegalArgumentException("Le pharmacien connecte est obligatoire.");
        }
        if (requests == null || requests.isEmpty()) {
            throw new IllegalArgumentException("Aucun medicament selectionne pour la dispensation.");
        }

        Prescription prescription = prescriptionService.getPrescriptionByNumber(prescriptionNumber);
        if (prescription == null) {
            throw new IllegalArgumentException("Prescription introuvable.");
        }
        if (prescription.getStatus() == PrescriptionStatus.DISPENSED) {
            throw new IllegalArgumentException("Cette prescription a deja ete completement dispensee.");
        }

        List<PrescriptionItem> allItems = prescriptionService.getPrescriptionItems(prescription.getId());
        if (allItems.isEmpty()) {
            throw new IllegalArgumentException("Aucun medicament a dispenser pour cette prescription.");
        }

        for (ItemRequest req : requests) {
            PrescriptionItem item = allItems.stream()
                    .filter(i -> i.getId() == req.prescriptionItemId)
                    .findFirst()
                    .orElse(null);
            if (item == null) {
                throw new IllegalArgumentException("Medicament selectionne introuvable dans la prescription.");
            }
            if (req.quantity <= 0) {
                throw new IllegalArgumentException("La quantite a dispenser doit etre superieure a 0.");
            }
            if (req.quantity > item.getRemainingQuantity()) {
                throw new IllegalArgumentException("Quantite demandee superieure a la quantite restante pour un medicament.");
            }
        }

        boolean previousAutoCommit;
        try {
            previousAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);

            boolean allItemsFullyDispensed = true;
            for (PrescriptionItem item : allItems) {
                int totalToDispense = requests.stream()
                        .filter(r -> r.prescriptionItemId == item.getId())
                        .mapToInt(r -> r.quantity)
                        .sum();
                if (item.getDispensedQuantity() + totalToDispense < item.getPrescribedQuantity()) {
                    allItemsFullyDispensed = false;
                    break;
                }
            }

            Dispensation dispensation = new Dispensation();
            dispensation.setPrescriptionId(prescription.getId());
            dispensation.setPharmacistRpps(pharmacistRpps.trim());
            dispensation.setDispensationDate(LocalDateTime.now());
            dispensation.setType(allItemsFullyDispensed ? DispensationType.COMPLETE : DispensationType.PARTIAL);
            dispensation.setComment(comment == null || comment.isBlank()
                    ? "Dispensation effectuee depuis le module scan/validation"
                    : comment.trim());
            dispensationRepository.save(dispensation);

            for (ItemRequest req : requests) {
                PrescriptionItem item = allItems.stream()
                        .filter(i -> i.getId() == req.prescriptionItemId)
                        .findFirst()
                        .orElseThrow();

                item.setDispensedQuantity(item.getDispensedQuantity() + req.quantity);
                prescriptionItemRepository.update(item);

                DispensationItem dispensationItem = new DispensationItem();
                dispensationItem.setDispensationId(dispensation.getId());
                dispensationItem.setPrescriptionItemId(item.getId());
                dispensationItem.setDispensedQuantity(req.quantity);
                dispensationItemRepository.save(dispensationItem);
            }

            boolean prescriptionFullyDispensed = allItems.stream()
                    .allMatch(item -> item.getDispensedQuantity() >= item.getPrescribedQuantity());
            prescription.setStatus(prescriptionFullyDispensed ? PrescriptionStatus.DISPENSED : PrescriptionStatus.PARTIALLY_DISPENSED);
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

    private void restoreAutoCommitQuietly() {
        try {
            connection.setAutoCommit(true);
        } catch (SQLException ignored) {
        }
    }
}
