package com.medimanager.controller.helper;

import com.medimanager.model.Doctor;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class PrescriptionDetailsFormatter {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private PrescriptionDetailsFormatter() {
    }

    public static String safe(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }

    public static String formatDateTime(LocalDateTime value) {
        return value == null ? "-" : DATE_TIME_FORMATTER.format(value);
    }

    public static String buildDoctorName(Doctor doctor) {
        String firstName = doctor.getFirstName() == null ? "" : doctor.getFirstName().trim();
        String lastName = doctor.getLastName() == null ? "" : doctor.getLastName().trim();
        String fullName = (firstName + " " + lastName).trim();
        return fullName.isEmpty() ? "-" : fullName;
    }
}
