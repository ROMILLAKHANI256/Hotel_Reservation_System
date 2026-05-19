

package com.fx.Hotel_Reservation_System.controller;

import com.fx.Hotel_Reservation_System.databses.DatabaseHelper;
import com.fx.Hotel_Reservation_System.models.Feedback;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class MainController {

    @FXML private TabPane tabPane;
    @FXML private Tab welcomeTab;
    @FXML private Tab feedbackTab;

    @FXML private ImageView welcomeVideoPlaceholder;

    @FXML private TextField feedbackPhoneField;
    @FXML private TextField feedbackNameField;
    @FXML private TextArea feedbackField;
    @FXML private ComboBox<String> ratingComboBox;
    @FXML private Label feedbackMessageLabel;

    private static final Logger logger = Logger.getLogger(MainController.class.getName());


    static {
        try {
            java.util.logging.FileHandler fileHandler = new java.util.logging.FileHandler("main_controller_logs.log", true);
            fileHandler.setFormatter(new java.util.logging.SimpleFormatter());
            logger.addHandler(fileHandler);
            logger.setLevel(Level.ALL);
        } catch (java.io.IOException e) {
            logger.log(Level.SEVERE, "Failed to setup file logger for MainController", e);
        }
    }
    @FXML
    public void initialize() {
        // Populate rating options
        ratingComboBox.getItems().addAll("1", "2", "3", "4", "5");

        // Disable input until guest is verified
        feedbackField.setDisable(true);
        ratingComboBox.setDisable(true);
    }

    @FXML
    public void handleAdminLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/fx/Hotel_Reservation_System/AdminLogin.fxml"));
            Parent root = loader.load();

            Stage popupStage = new Stage();
            popupStage.setTitle("Admin Login");
            popupStage.setScene(new Scene(root));
            popupStage.setResizable(false);
            popupStage.initModality(Modality.APPLICATION_MODAL);
            popupStage.showAndWait();
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Could not load admin login.", e);
            showError("Could not open Admin Login.");
        }
    }

    @FXML
    public void goToGuestsTab() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/fx/Hotel_Reservation_System/kiosk.fxml"));
            Parent root = loader.load();

            Stage popupStage = new Stage();
            popupStage.setTitle("Kiosk Booking");
            popupStage.setScene(new Scene(root));
            popupStage.setResizable(false);
            popupStage.initModality(Modality.APPLICATION_MODAL);
            popupStage.showAndWait();
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Could not load kiosk.", e);
            showError("Could not open Kiosk.");
        }
    }

    @FXML
    public void goToFeedbackTab() {
        tabPane.getSelectionModel().select(feedbackTab);
    }

    @FXML
    public void verifyFeedbackEligibility() {
        String name = feedbackNameField.getText().trim();
        String phone = feedbackPhoneField.getText().trim();

        if (name.isEmpty() || phone.isEmpty()) {
            showError("Please enter both name and phone number.");
            return;
        }

        boolean eligible = DatabaseHelper.isGuestEligibleForFeedback(name, phone);
        if (eligible) {
            showMessage("Guest verified. You may submit feedback.");
            feedbackField.setDisable(false);
            ratingComboBox.setDisable(false);
        } else {
            showError("Not eligible or already submitted feedback.");
        }
    }

    @FXML
    public void handleSubmitFeedback() {
        String name = feedbackNameField.getText().trim();
        String phone = feedbackPhoneField.getText().trim();
        String comments = feedbackField.getText().trim();
        String ratingValue = ratingComboBox.getValue();

        if (name.isEmpty() || phone.isEmpty() || comments.isEmpty() || ratingValue == null) {
            showError("All fields are required.");
            return;
        }

        Optional<Integer> guestIdOpt = DatabaseHelper.getGuestIdByNameAndPhone(name, phone);
        if (guestIdOpt.isEmpty()) {
            showError("Guest not found.");
            return;
        }

        int guestID = guestIdOpt.get();
        int reservationID = DatabaseHelper.getReservationIdByGuestId(guestID);
        int rating = Integer.parseInt(ratingValue);

        Feedback feedback = new Feedback(0, guestID, reservationID, comments, rating);
        boolean success = DatabaseHelper.saveFeedback(feedback);

        if (success) {
            showMessage("Thank you for your feedback!");
            clearForm();
        } else {

            logger.log(Level.SEVERE, "Could not submit feedback." );
            showError("Error submitting feedback. Try again.");
        }
    }

    private void clearForm() {
        feedbackPhoneField.clear();
        feedbackNameField.clear();
        feedbackField.clear();
        ratingComboBox.getSelectionModel().clearSelection();
        feedbackField.setDisable(true);
        ratingComboBox.setDisable(true);
    }

    private void showError(String msg) {
        feedbackMessageLabel.setText(msg);
        feedbackMessageLabel.setStyle("-fx-text-fill: red;");
    }

    private void showMessage(String msg) {
        feedbackMessageLabel.setText(msg);
        feedbackMessageLabel.setStyle("-fx-text-fill: green;");
    }

    public void returnback(ActionEvent actionEvent) {
        tabPane.getSelectionModel().select(welcomeTab);
    }
}
