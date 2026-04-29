package com.medimanager.service;

import com.medimanager.model.Doctor;
import com.medimanager.repository.DoctorRepository;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class DoctorService {

    private static final Logger LOGGER = Logger.getLogger(DoctorService.class.getName());

    private final DoctorRepository doctorRepository;

    public DoctorService() {
        this.doctorRepository = new DoctorRepository();
    }

    public List<Doctor> getActiveDoctors() {
        try {
            return doctorRepository.findAllActive();
        } catch (SQLException e) {
            LOGGER.severe("Error loading doctors: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public Doctor getDoctorByRpps(String rpps) {
        try {
            return doctorRepository.findByRpps(rpps);
        } catch (SQLException e) {
            LOGGER.severe("Error loading doctor: " + e.getMessage());
            return null;
        }
    }
}
