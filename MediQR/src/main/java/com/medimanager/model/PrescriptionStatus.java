package com.medimanager.model;

/**
 * Available statuses for a prescription in the MediQR workflow.
 */
public enum PrescriptionStatus {
    ACTIVE,
    IN_PROGRESS,
    PARTIALLY_DISPENSED,
    DISPENSED,
    EXPIRED,
    CANCELLED
}
