package com.medimanager.model;

/**
 * Represents the role of an authenticated user in the MediQR system.
 * <p>
 * The login system supports four roles: doctors, pharmacists, patients and admins.
 * Note: patient and admin login are reserved for future implementation;
 * currently only {@link #DOCTOR} and {@link #PHARMACIST} are functional.
 */
public enum UserRole {
    DOCTOR,
    PHARMACIST,
    PATIENT,
    ADMIN
}
