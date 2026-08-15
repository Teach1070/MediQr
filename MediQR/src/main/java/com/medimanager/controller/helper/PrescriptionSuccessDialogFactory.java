package com.medimanager.controller.helper;

import com.medimanager.model.Prescription;
import com.medimanager.service.QRCodeService;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

/**
 * Builds the success dialog shown after a prescription and QR code are created.
 */
public class PrescriptionSuccessDialogFactory {

    private final QRCodeService qrCodeService;

    public PrescriptionSuccessDialogFactory(QRCodeService qrCodeService) {
        this.qrCodeService = qrCodeService;
    }

    public void show(Prescription prescription) {
        ImageView imageView = new ImageView(generateQrCodeImage(prescription));
        imageView.setFitWidth(250);
        imageView.setFitHeight(250);
        imageView.setPreserveRatio(true);

        Button saveButton = new Button("Sauvegarder l'image QR");
        Label numberLabel = new Label("Numero : " + prescription.getNumber());
        numberLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14;");

        VBox content = new VBox(15,
                new Label("Prescription creee avec succes !"),
                numberLabel,
                imageView,
                saveButton
        );
        content.setAlignment(Pos.CENTER);
        content.setStyle("-fx-padding: 20;");

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Prescription creee");
        dialog.setHeaderText("Prescription et QR Code generes");
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK);

        saveButton.setOnAction(event -> saveQrCode(prescription, dialog));
        dialog.showAndWait();
    }

    private Image generateQrCodeImage(Prescription prescription) {
        try {
            var bufferedImage = qrCodeService.generateQRCodeImage(prescription);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            ImageIO.write(bufferedImage, "png", out);
            return new Image(new ByteArrayInputStream(out.toByteArray()));
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate QR code image", e);
        }
    }

    private void saveQrCode(Prescription prescription, Dialog<ButtonType> dialog) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Sauvegarder le QR Code");
        chooser.setInitialFileName("QR-" + prescription.getNumber() + ".png");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PNG", "*.png"));

        var file = chooser.showSaveDialog(dialog.getDialogPane().getScene().getWindow());
        if (file == null) {
            return;
        }

        try {
            qrCodeService.saveQRCodeToFile(prescription, file);
            new Alert(Alert.AlertType.INFORMATION, "Image sauvegardee !").showAndWait();
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Erreur : " + e.getMessage()).showAndWait();
        }
    }
}
