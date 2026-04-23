package com.medimanager.service;

import com.medimanager.model.DoctorVerificationStatus;
import com.medimanager.repository.DatabaseConnection;
import com.medimanager.repository.DatabaseInitializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DoctorVerificationServiceTest {

    private DoctorVerificationService service;

    @BeforeEach
    void setUp() {
        DatabaseConnection.setTestDatabasePath("data/mediqr_test.db");
        DatabaseInitializer.resetDatabase();
        service = new DoctorVerificationService();
    }

    @Test
    void verifyDoctor_returnsValidForActiveDoctor() {
        assertTrue(service.isValidRppsFormat("12345678901"));
        assertTrue(service.doctorExists("12345678901"));
        assertTrue(service.isDoctorActive("12345678901"));
        assertEquals(DoctorVerificationStatus.VALID, service.verifyDoctor("12345678901"));
    }

    @Test
    void verifyDoctor_returnsInactiveForInactiveDoctor() {
        assertTrue(service.doctorExists("12345678905"));
        assertFalse(service.isDoctorActive("12345678905"));
        assertEquals(DoctorVerificationStatus.INACTIVE, service.verifyDoctor("12345678905"));
    }

    @Test
    void verifyDoctor_returnsUnknownForUnknownOrInvalidRpps() {
        assertEquals(DoctorVerificationStatus.UNKNOWN, service.verifyDoctor("99999999999"));
        assertEquals(DoctorVerificationStatus.UNKNOWN, service.verifyDoctor("abc"));
    }
}
