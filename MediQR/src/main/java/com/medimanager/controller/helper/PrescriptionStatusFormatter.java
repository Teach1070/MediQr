package com.medimanager.controller.helper;

/**
 * Presentation helper for prescription statuses in JavaFX labels.
 */
public final class PrescriptionStatusFormatter {

    private PrescriptionStatusFormatter() {
    }

    public static String format(String status) {
        return switch (status) {
            case "ACTIVE" -> "Active";
            case "EXPIRED" -> "Expiree";
            case "PARTIALLY_DISPENSED" -> "Partiellement delivree";
            case "DISPENSED" -> "Delivree";
            case "CANCELLED" -> "Annulee";
            default -> status;
        };
    }

    public static String style(String status) {
        return switch (status) {
            case "ACTIVE" -> "-fx-text-fill: #2e7d32; -fx-font-weight: bold;";
            case "EXPIRED", "CANCELLED" -> "-fx-text-fill: #c62828; -fx-font-weight: bold;";
            case "PARTIALLY_DISPENSED" -> "-fx-text-fill: #f9a825; -fx-font-weight: bold;";
            case "DISPENSED" -> "-fx-text-fill: #1565c0; -fx-font-weight: bold;";
            default -> "";
        };
    }
}
