package com.medimanager.service;

import com.medimanager.model.Prescription;
import com.medimanager.model.PrescriptionStatus;
import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;
import java.io.File;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class QRCodeServiceTest {

    private final PrescriptionService prescriptionService = new PrescriptionService();
    private final QRCodeService qrCodeService = new QRCodeService(prescriptionService);

    @Test
    void testGenerateQRCodeData() {
        Prescription prescription = new Prescription();
        prescription.setNumber("RX-2025-000001");
        prescription.setDoctorRpps("12345678901");
        prescription.setPatientSsn("123456789012345");

        String data = qrCodeService.generateQRCodeData(prescription);

        assertNotNull(data);
        assertTrue(data.startsWith("MEDIQR|"));
        assertEquals("MEDIQR|RX-2025-000001|12345678901|123456789012345", data);
    }

    @Test
    void testGenerateQRCodeDataWithNullOptionalFields() {
        Prescription prescription = new Prescription();
        prescription.setNumber("RX-2025-000002");

        String data = qrCodeService.generateQRCodeData(prescription);

        assertEquals("MEDIQR|RX-2025-000002||", data);
    }

    @Test
    void testGenerateQRCodeDataNullPrescriptionThrows() {
        assertThrows(IllegalArgumentException.class, () -> qrCodeService.generateQRCodeData(null));
    }

    @Test
    void testGenerateQRCodeDataNullNumberThrows() {
        Prescription prescription = new Prescription();
        assertThrows(IllegalArgumentException.class, () -> qrCodeService.generateQRCodeData(prescription));
    }

    @Test
    void testGenerateQRCodeImage() {
        Prescription prescription = new Prescription();
        prescription.setNumber("RX-2025-000003");
        prescription.setDoctorRpps("12345678901");
        prescription.setPatientSsn("123456789012345");

        BufferedImage image = qrCodeService.generateQRCodeImage(prescription);

        assertNotNull(image);
        assertEquals(300, image.getWidth());
        assertEquals(300, image.getHeight());
    }

    @Test
    void testDecodeRoundtrip() {
        Prescription prescription = new Prescription();
        prescription.setNumber("RX-2025-000004");
        prescription.setDoctorRpps("98765432109");
        prescription.setPatientSsn("987654321098765");

        BufferedImage image = qrCodeService.generateQRCodeImage(prescription);
        String decoded = qrCodeService.decodeQRCode(image);

        assertEquals("MEDIQR|RX-2025-000004|98765432109|987654321098765", decoded);
    }

    @Test
    void testSaveAndDecodeFromFile() throws Exception {
        Prescription prescription = new Prescription();
        prescription.setNumber("RX-2025-000005");
        prescription.setDoctorRpps("11111111111");
        prescription.setPatientSsn("222222222222222");

        File tempFile = File.createTempFile("qrcode_test", ".png");
        tempFile.deleteOnExit();

        qrCodeService.saveQRCodeToFile(prescription, tempFile);
        assertTrue(tempFile.exists());
        assertTrue(tempFile.length() > 0);

        String decoded = qrCodeService.decodeQRCode(tempFile);
        assertEquals("MEDIQR|RX-2025-000005|11111111111|222222222222222", decoded);
    }

    @Test
    void testDecodeNoQRCodeThrows() {
        BufferedImage blankImage = new BufferedImage(100, 100, BufferedImage.TYPE_INT_RGB);
        assertThrows(RuntimeException.class, () -> qrCodeService.decodeQRCode(blankImage));
    }

    @Test
    void testParseAndFindPrescriptionInvalidFormat() {
        assertThrows(IllegalArgumentException.class, () -> qrCodeService.parseAndFindPrescription("INVALID|DATA"));
    }
}
