package com.medimanager.controller.helper;

import com.medimanager.model.Prescription;
import com.medimanager.service.QRCodeService;
import javafx.geometry.Pos;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;

import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * Builds the QR preview dialog for prescription details.
 */
public class PrescriptionQrDialogFactory {

    private final QRCodeService qrCodeService;

    public PrescriptionQrDialogFactory(QRCodeService qrCodeService) {
        this.qrCodeService = qrCodeService;
    }

    public void show(Prescription prescription, String qrData) throws IOException {
        ImageView imageView = new ImageView(generateQrImage(prescription));
        imageView.setPreserveRatio(true);
        imageView.setFitWidth(300);

        Label dataLabel = new Label("Donnees : " + qrData);
        dataLabel.setWrapText(true);
        dataLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #666;");

        VBox content = new VBox(15, imageView, dataLabel);
        content.setAlignment(Pos.CENTER);

        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("QR Code - Prescription");
        dialog.setHeaderText("Prescription numero " + prescription.getNumber());
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().add(javafx.scene.control.ButtonType.OK);
        dialog.showAndWait();
    }

    private Image generateQrImage(Prescription prescription) throws IOException {
        var bufferedImage = qrCodeService.generateQRCodeImage(prescription);
        ByteArrayOutputStream os = new ByteArrayOutputStream();
        ImageIO.write(bufferedImage, "png", os);
        return new Image(new ByteArrayInputStream(os.toByteArray()));
    }
}
