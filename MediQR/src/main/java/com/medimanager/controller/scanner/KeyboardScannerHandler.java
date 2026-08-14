package com.medimanager.controller.scanner;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

import java.util.function.Consumer;

/**
 * Handles USB scanner keyboard bursts outside the JavaFX controller.
 */
public class KeyboardScannerHandler {

    private static final long SCAN_TIMEOUT_MS = 80;

    private final TextField scanInputField;
    private final Consumer<String> scanConsumer;
    private final StringBuilder scanBuffer = new StringBuilder();

    private long lastKeyTime;

    public KeyboardScannerHandler(TextField scanInputField, Consumer<String> scanConsumer) {
        this.scanInputField = scanInputField;
        this.scanConsumer = scanConsumer;
    }

    public void install() {
        Platform.runLater(() -> {
            if (scanInputField.getScene() == null) {
                scanInputField.sceneProperty().addListener((obs, oldScene, newScene) -> {
                    if (newScene != null) {
                        attachSceneFilter(newScene);
                    }
                });
            } else {
                attachSceneFilter(scanInputField.getScene());
            }
        });
    }

    private void attachSceneFilter(Scene scene) {
        scene.addEventFilter(KeyEvent.KEY_TYPED, event -> {
            String character = event.getCharacter();
            if (character == null || character.isEmpty()) {
                return;
            }

            long now = System.currentTimeMillis();
            if (now - lastKeyTime > SCAN_TIMEOUT_MS && scanBuffer.length() > 0) {
                scanBuffer.setLength(0);
            }
            lastKeyTime = now;

            if (!Character.isISOControl(character.charAt(0))) {
                scanBuffer.append(character);
                scanInputField.setText(scanBuffer.toString());
                scanInputField.positionCaret(scanBuffer.length());
            }
        });

        scene.addEventFilter(KeyEvent.KEY_RELEASED, event -> {
            if (event.getCode() != KeyCode.ENTER) {
                return;
            }

            long now = System.currentTimeMillis();
            boolean wasScanBurst = (now - lastKeyTime <= SCAN_TIMEOUT_MS) || scanBuffer.length() > 0;

            if (wasScanBurst && scanBuffer.length() > 0) {
                String scanned = scanBuffer.toString().trim();
                scanBuffer.setLength(0);
                if (!scanned.isEmpty()) {
                    scanInputField.setText(scanned);
                    scanConsumer.accept(scanned);
                }
            } else {
                String manualText = scanInputField.getText().trim();
                if (!manualText.isEmpty()) {
                    scanConsumer.accept(manualText);
                    scanInputField.clear();
                }
            }
        });
    }
}
