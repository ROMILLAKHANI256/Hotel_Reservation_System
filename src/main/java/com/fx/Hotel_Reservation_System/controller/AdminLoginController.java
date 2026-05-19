

package com.fx.Hotel_Reservation_System.controller;

import com.fx.Hotel_Reservation_System.databses.DatabaseHelper;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.event.ActionEvent;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class AdminLoginController {

    private static final Logger logger = Logger.getLogger(AdminLoginController.class.getName());
    static {
        try {

            // Setup file handler for logger
            FileHandler fileHandler = new FileHandler("adminSystem_logs.%g.log", true); // append=true
            fileHandler.setFormatter(new SimpleFormatter());
            logger.addHandler(fileHandler);
            logger.setLevel(Level.ALL);


        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to setup logger file handler", e);
        }
    }
    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    // Called when user clicks Login button
    @FXML
    private void handleLogin(ActionEvent event) throws IOException {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        errorLabel.setVisible(false);

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Username and password are required.");
            errorLabel.setVisible(true);
            logger.warning("Login attempt failed: empty username or password.");
            return;
        }

        logger.info("Login attempt for username: " + username);

        // Check credentials via DatabaseHelper
        boolean valid = DatabaseHelper.validateAdminCredentials(username, password);

        if (valid) {
            logger.info("Login successful for username: " + username);
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/fx/Hotel_Reservation_System/admin.fxml"));
            Parent root = loader.load();

            Stage popupStage = new Stage();
            popupStage.setTitle("Admin Dashboard");
            popupStage.initModality(Modality.APPLICATION_MODAL);
            popupStage.setScene(new Scene(root));
            popupStage.setResizable(false);
            popupStage.showAndWait();
        } else {
            errorLabel.setText("Invalid username or password.");
            errorLabel.setVisible(true);
            logger.warning("Login failed for username: " + username);
        }
    }

    // Called when user clicks Cancel button
    @FXML
    private void handleBack(ActionEvent event) throws IOException {
        logger.info("Back button pressed on Admin Login screen.");
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/fx/Hotel_Reservation_System/mainbooking.fxml"));
        Parent root = loader.load();

        Stage popupStage = new Stage();
        popupStage.setTitle("Main Booking");
        popupStage.initModality(Modality.APPLICATION_MODAL);
        popupStage.setScene(new Scene(root));
        popupStage.setResizable(false);
        popupStage.showAndWait();
    }
}
