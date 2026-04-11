package com.medimanager.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * Controller for the login view.
 * 
 * Handles user authentication and navigation to the main application.
 * 
 * @author Adem
 * @version 1.0
 */
public class LoginController {
    
    @FXML
    private TextField emailField;
    
    @FXML
    private PasswordField passwordField;
    
    @FXML
    private Button loginButton;
    
    /**
     * Initializes the controller.
     * Called automatically after FXML is loaded.
     */
    @FXML
    public void initialize() {
        System.out.println("LoginController initialized");
        
        // For now, just print credentials when login is clicked
        loginButton.setOnAction(event -> handleLogin());
    }
    
    /**
     * Handles the login button click.
     */
    private void handleLogin() {
        String email = emailField.getText();
        String password = passwordField.getText();
        
        System.out.println("Login attempt: " + email);
        
        // TODO: Implement actual authentication
        // For testing, just accept any input
        System.out.println("TODO: Implement authentication logic");
    }
}
