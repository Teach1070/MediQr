package com.medimanager.service;

import com.medimanager.model.Doctor;
import com.medimanager.model.DoctorVerificationStatus;
import com.medimanager.repository.DoctorRepository;

import java.sql.SQLException;
import java.util.Set;
import java.util.regex.Pattern;

public class DoctorVerificationService {

    private static final Pattern RPPS_PATTERN = Pattern.compile("^\\d{11}$");

    private final DoctorRepository doctorRepository;
    private final Set<String> suspiciousRppsList;

    public DoctorVerificationService() {
        this(new DoctorRepository(), Set.of());
    }

    DoctorVerificationService(DoctorRepository doctorRepository, Set<String> suspiciousRppsList) {
        this.doctorRepository = doctorRepository;
        this.suspiciousRppsList = suspiciousRppsList;
    }

    public boolean isValidRppsFormat(String rpps) {
        return rpps != null && RPPS_PATTERN.matcher(rpps.trim()).matches();
    }

    public boolean doctorExists(String rpps) {
        return findDoctor(rpps) != null;
    }

    public boolean isDoctorActive(String rpps) {
        Doctor doctor = findDoctor(rpps);
        return doctor != null && doctor.isActive();
    }

    public DoctorVerificationStatus verifyDoctor(String rpps) {
        String normalizedRpps = rpps == null ? null : rpps.trim();
        if (!isValidRppsFormat(normalizedRpps)) {
            return DoctorVerificationStatus.UNKNOWN;
        }
        if (suspiciousRppsList.contains(normalizedRpps)) {
            return DoctorVerificationStatus.SUSPICIOUS;
        }

        Doctor doctor = findDoctor(normalizedRpps);
        if (doctor == null) {
            return DoctorVerificationStatus.UNKNOWN;
        }
        if (!doctor.isActive()) {
            return DoctorVerificationStatus.INACTIVE;
        }
        return DoctorVerificationStatus.VALID;
    }

    private Doctor findDoctor(String rpps) {
        if (rpps == null) {
            return null;
        }
        try {
            return doctorRepository.findByRpps(rpps.trim());
        } catch (SQLException e) {
            throw new RuntimeException("Failed to verify doctor", e);
        }
    }
}
