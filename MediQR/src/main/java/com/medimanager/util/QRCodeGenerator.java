package com.medimanager.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Utility class for generating QR code images using ZXing.
 */
public class QRCodeGenerator {

    private static final String CHARSET = "UTF-8";

    private QRCodeGenerator() {
        // Utility class
    }

    /**
     * Generates a QR code image from the given text.
     *
     * @param text   the text to encode
     * @param width  image width in pixels
     * @param height image height in pixels
     * @return the generated QR code image
     * @throws WriterException if encoding fails
     */
    public static BufferedImage generateQRCodeImage(String text, int width, int height) throws WriterException {
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.CHARACTER_SET, CHARSET);
        hints.put(EncodeHintType.MARGIN, 1);

        QRCodeWriter writer = new QRCodeWriter();
        BitMatrix bitMatrix = writer.encode(text, BarcodeFormat.QR_CODE, width, height, hints);
        return MatrixToImageWriter.toBufferedImage(bitMatrix);
    }

    /**
     * Generates and saves a QR code image to a file.
     *
     * @param text   the text to encode
     * @param width  image width in pixels
     * @param height image height in pixels
     * @param file   the destination file (extension determines format: png/jpg)
     * @throws WriterException if encoding fails
     * @throws IOException     if writing the file fails
     */
    public static void saveQRCodeToFile(String text, int width, int height, File file) throws WriterException, IOException {
        BufferedImage image = generateQRCodeImage(text, width, height);
        String format = file.getName().toLowerCase().endsWith(".png") ? "png" : "jpg";
        ImageIO.write(image, format, file);
    }
}
