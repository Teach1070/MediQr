package com.medimanager.service;

import com.medimanager.model.Doctor;
import com.medimanager.repository.DoctorRepository;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DoctorService {

    private final DoctorRepository doctorRepository;

    public DoctorService() {
        this.doctorRepository = new DoctorRepository();
    }

    public List<Doctor> getActiveDoctors() {
        try {
            return doctorRepository.findAllActive();
        } catch (SQLException e) {
            System.err.println("Error loading doctors: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public Doctor getDoctorByRpps(String rpps) {
        try {
            return doctorRepository.findByRpps(rpps);
        } catch (SQLException e) {
            System.err.println("Error loading doctor: " + e.getMessage());
            return null;
        }
    }
}
