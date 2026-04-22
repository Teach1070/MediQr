package com.medimanager.service;

import com.medimanager.model.Prescription;
import com.medimanager.util.QRCodeGenerator;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.NotFoundException;
import com.google.zxing.Result;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * Service layer for QR code generation and decoding related to prescriptions.
 *
 * Encodes prescription data (number, doctor RPPS, patient SSN) into a QR code
 * and decodes scanned QR codes back to retrieve prescription information.
 */
public class QRCodeService {

    private static final int DEFAULT_SIZE = 300;
    private static final String APP_PREFIX = "MEDIQR";

    private final PrescriptionService prescriptionService;

    public QRCodeService() {
        this(new PrescriptionService());
    }

    QRCodeService(PrescriptionService prescriptionService) {
        this.prescriptionService = prescriptionService;
    }

    /**
     * Generates the raw data string to be encoded in a QR code.
     * Format: MEDIQR|prescriptionNumber|doctorRpps|patientSsn
     *
     * @param prescription the prescription to encode
     * @return formatted QR data string
     */
    public String generateQRCodeData(Prescription prescription) {
        if (prescription == null || prescription.getNumber() == null) {
            throw new IllegalArgumentException("Prescription with a valid number is required");
        }
        return String.format("%s|%s|%s|%s",
                APP_PREFIX,
                prescription.getNumber(),
                prescription.getDoctorRpps() != null ? prescription.getDoctorRpps() : "",
                prescription.getPatientSsn() != null ? prescription.getPatientSsn() : "");
    }

    /**
     * Generates a QR code image for the given prescription.
     *
     * @param prescription the prescription to encode
     * @return QR code image (300x300)
     */
    public BufferedImage generateQRCodeImage(Prescription prescription) {
        try {
            String data = generateQRCodeData(prescription);
            return QRCodeGenerator.generateQRCodeImage(data, DEFAULT_SIZE, DEFAULT_SIZE);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate QR code image", e);
        }
    }

    /**
     * Generates a QR code and saves it to a file.
     *
     * @param prescription the prescription to encode
     * @param file         the destination file
     */
    public void saveQRCodeToFile(Prescription prescription, File file) {
        try {
            String data = generateQRCodeData(prescription);
            QRCodeGenerator.saveQRCodeToFile(data, DEFAULT_SIZE, DEFAULT_SIZE, file);
        } catch (Exception e) {
            throw new RuntimeException("Failed to save QR code to file", e);
        }
    }

    /**
     * Decodes a QR code from an image file.
     *
     * @param file the image file containing the QR code
     * @return the decoded text
     */
    public String decodeQRCode(File file) {
        try {
            BufferedImage image = ImageIO.read(file);
            if (image == null) {
                throw new IllegalArgumentException("Could not read image file: " + file.getName());
            }
            return decodeQRCode(image);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read QR code from file", e);
        }
    }

    /**
     * Decodes a QR code from a BufferedImage.
     *
     * @param image the image containing the QR code
     * @return the decoded text
     */
    public String decodeQRCode(BufferedImage image) {
        try {
            BufferedImageLuminanceSource source = new BufferedImageLuminanceSource(image);
            BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));
            Result result = new MultiFormatReader().decode(bitmap);
            return result.getText();
        } catch (NotFoundException e) {
            throw new RuntimeException("No QR code found in image", e);
        }
    }

    /**
     * Parses QR data and looks up the corresponding prescription in the database.
     *
     * @param qrData the decoded QR string
     * @return the matching prescription, or null if not found
     */
    public Prescription parseAndFindPrescription(String qrData) {
        qrData = normalizeScannedData(qrData);
        if (qrData == null || !qrData.startsWith(APP_PREFIX)) {
            throw new IllegalArgumentException("Invalid QR code data format");
        }
        String[] parts = qrData.split("\\|");
        if (parts.length < 2) {
            throw new IllegalArgumentException("Invalid QR code data format");
        }
        String prescriptionNumber = parts[1];
        Prescription prescription = prescriptionService.getPrescriptionByNumber(prescriptionNumber);
        if (prescription != null) {
            return prescription;
        }
        return prescriptionService.getPrescriptionByQrCodeData(qrData);
    }

    /**
     * Normalizes scanner keyboard-layout artifacts before parsing the QR payload.
     * Some USB scanners emulate a keyboard and may transform characters like
     * '|' into '^' and '-' into '§' depending on the host layout.
     *
     * @param qrData raw text received from the scanner
     * @return normalized payload suitable for parsing
     */
    public String normalizeScannedData(String qrData) {
        if (qrData == null) {
            return null;
        }

        String normalized = qrData.trim();
        if (!normalized.startsWith(APP_PREFIX)) {
            return normalized;
        }

        return normalized
                .replace('^', '|')
                .replace('§', '-');
    }
}
