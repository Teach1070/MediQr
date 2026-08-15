package com.medimanager.dto;

/**
 * User choice returned by the dispensation dialog.
 */
public record DispenseChoice(int prescriptionItemId, int quantity) {
}
