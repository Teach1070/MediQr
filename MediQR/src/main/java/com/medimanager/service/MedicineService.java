package com.medimanager.service;

import com.medimanager.model.Medicine;
import com.medimanager.repository.MedicineRepository;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MedicineService {

    private final MedicineRepository medicineRepository;

    public MedicineService() {
        this.medicineRepository = new MedicineRepository();
    }

    public List<Medicine> getActiveMedicines() {
        try {
            return medicineRepository.findAllActive();
        } catch (SQLException e) {
            System.err.println("Error loading medicines: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public Medicine getMedicineById(int id) {
        try {
            return medicineRepository.findById(id);
        } catch (SQLException e) {
            System.err.println("Error loading medicine: " + e.getMessage());
            return null;
        }
    }
}
