

package com.fx.Hotel_Reservation_System.controller;

import com.fx.Hotel_Reservation_System.databses.DatabaseHelper;
import com.fx.Hotel_Reservation_System.models.*;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.SpinnerValueFactory.IntegerSpinnerValueFactory;
import javafx.collections.ObservableList;
import javafx.collections.FXCollections;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class KioskController {


    public ListView<String> availableRoomList;
    // Guests Tab
    @FXML private Spinner<Integer> adultSpinner;
    @FXML private Spinner<Integer> childrenSpinner;

    // Dates Tab
    @FXML private DatePicker checkInDate;
    @FXML private DatePicker checkOutDate;

    // Rooms Tab
    @FXML private ListView<String> suggestedRoomList;
    @FXML private VBox manualRoomSelectionBox;
    @FXML private Label roomValidationMessage;

    // Guest Details Tab
    @FXML private TextField firstNameField, lastNameField, phoneField, emailField,
            addressField, cityField, postalCodeField, countryField;
    @FXML private DatePicker dobPicker;
    @FXML private TextArea specialRequestsArea;

    // Confirm Tab
    @FXML private TextArea bookingSummary;

    // Navigation tabs
    @FXML private TabPane tabPane;
    @FXML private Tab guestsTab, datesTab, roomsTab, detailsTab, confirmTab, finishTab;

    private List<Room> availableRooms;
    private List<Room> AllAvailableRooms;

    private static final Logger logger = Logger.getLogger(KioskController.class.getName());

    static {
        try {
            FileHandler fileHandler = new FileHandler("adminSystem_logs.%g.log", 1024 * 1024, 10, true);
            fileHandler.setFormatter(new SimpleFormatter());
            logger.addHandler(fileHandler);
            logger.setLevel(Level.ALL);
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to initialize logger", e);
        }
    }

    @FXML
    public void initialize() {
        adultSpinner.setValueFactory(new IntegerSpinnerValueFactory(1, 10, 1));
        childrenSpinner.setValueFactory(new IntegerSpinnerValueFactory(0, 10, 0));
    }

    @FXML
    private void goToDatesTab() {
        tabPane.getSelectionModel().select(datesTab);
    }

    @FXML
    private void goToRoomSelectionTab() {
        if (checkInDate.getValue() == null || checkOutDate.getValue() == null ||
                !checkOutDate.getValue().isAfter(checkInDate.getValue())) {
            logger.warning("Invalid dates selected: check-in " + checkInDate.getValue() + ", check-out " + checkOutDate.getValue());
            showAlert(AlertType.ERROR, "Invalid Dates", "Please select valid check-in and check-out dates.");
            return;
        }

        suggestRooms();
        availablerooms();
        tabPane.getSelectionModel().select(roomsTab);
    }

    @FXML
    private void validateAndGoToGuestDetailsTab() {
        if (suggestedRoomList.getSelectionModel().isEmpty()) {
            logger.warning("Attempted to proceed without selecting a room.");
            roomValidationMessage.setText("Please select a room.");
            return;
        }

        roomValidationMessage.setText("");
        tabPane.getSelectionModel().select(detailsTab);
    }

    @FXML
    private void goToConfirmTab() {
        if (!validateGuestDetails()) return;

        generateBookingSummary();
        tabPane.getSelectionModel().select(confirmTab);
    }

    @FXML
    private void confirmBooking() {
        // Step 1: Save guest
        String fullName = firstNameField.getText().trim() + " " + lastNameField.getText().trim();
        Guest guest = new Guest();
        guest.setName(fullName);
        guest.setPhoneNumber(phoneField.getText().trim());
        guest.setEmail(emailField.getText().trim());
        guest.setAddress(addressField.getText().trim());

        boolean guestSaved = DatabaseHelper.saveGuest(guest);
        if (!guestSaved) {
            logger.severe("Failed to save guest: " + fullName + ", phone: " + guest.getPhoneNumber());
            showAlert(AlertType.ERROR, "Error", "Failed to save guest.");
            return;
        }
        logger.info("Guest saved successfully: " + fullName);

        // Step 2: Get selected room
        String selectedRoomStr = suggestedRoomList.getSelectionModel().getSelectedItem();
        Room chosenRoom = matchRoomFromList(selectedRoomStr);
        if (chosenRoom == null) {
            logger.warning("No matching room found for selected room string: " + selectedRoomStr);
            showAlert(AlertType.ERROR, "Error", "No matching room found.");
            return;
        }

        // Step 3: Save reservation
        Reservation reservation = new Reservation();
        reservation.setGuestID(guest.getGuestID());
        reservation.setRoomID(chosenRoom.getRoomID());
        reservation.setCheckInDate(checkInDate.getValue());
        reservation.setCheckOutDate(checkOutDate.getValue());
        reservation.setNumberOfGuests(adultSpinner.getValue() + childrenSpinner.getValue());
        reservation.setStatus("Booked");

        int reservationID = DatabaseHelper.saveReservation(reservation);
        if (reservationID == -1) {
            logger.severe("Failed to save reservation for guestID: " + guest.getGuestID());
            showAlert(AlertType.ERROR, "Error", "Failed to save reservation.");
            return;
        }
        logger.info("Reservation saved successfully, ID: " + reservationID);

        // Step 4: Mark room as booked
        DatabaseHelper.updateRoomStatus(chosenRoom.getRoomID(), "Booked");
        logger.info("Room status updated to Booked for roomID: " + chosenRoom.getRoomID());

        tabPane.getSelectionModel().select(finishTab);
    }

    private Room matchRoomFromList(String selectedRoomStr) {
        if (availableRooms == null) return null;
        for (Room r : availableRooms) {
            String label = "1 x " + capitalize(r.getRoomType().name().toLowerCase()) + " Room";
            if (selectedRoomStr.contains(label)) return r;
        }
        return availableRooms.isEmpty() ? null : availableRooms.get(0);
    }

    private void showAlert(AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private boolean validateGuestDetails() {
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        // Optional fields
        String address = addressField.getText().trim();
        String city = cityField.getText().trim();
        String postalCode = postalCodeField.getText().trim();
        String country = countryField.getText().trim();
        LocalDate dob = dobPicker.getValue();
        StringBuilder errors = new StringBuilder();

        // Required field checks and patterns for names and phone
        if (firstName.isEmpty()) {
            errors.append("First Name is required.\n");
        } else if (!firstName.matches("[a-zA-Z\\s\\-]+")) {
            errors.append("First Name can only contain letters, spaces, or hyphens.\n");
        }

        if (lastName.isEmpty()) {
            errors.append("Last Name is required.\n");
        } else if (!lastName.matches("[a-zA-Z\\s\\-]+")) {
            errors.append("Last Name can only contain letters, spaces, or hyphens.\n");
        }

        if (phone.isEmpty()) {
            errors.append("Phone number is required.\n");
        } else if (!phone.matches("\\d{10}")) {
            errors.append("Phone number must be exactly 10 digits.\n");
        }

        // Optional email format validation if not empty
        if (!email.isEmpty() && !email.matches("^[\\w-.]+@[\\w-]+\\.[a-zA-Z]{2,}$")) {
            errors.append("Email format is invalid.\n");
        }

        // Optional DOB validation: cannot be future date
        if (dob != null && dob.isAfter(LocalDate.now())) {
            errors.append("Date of Birth cannot be in the future.\n");
        }

        // You can add postal code format validation if needed (optional)

        if (errors.length() > 0) {
            logger.warning("Guest details validation errors: " + errors.toString().replace("\n", "; "));
            showAlert(Alert.AlertType.ERROR, "Validation Errors", errors.toString());
            return false;
        }

        // Trim fields after validation to keep data clean if you want
        firstNameField.setText(firstName);
        lastNameField.setText(lastName);
        phoneField.setText(phone);
        emailField.setText(email);
        addressField.setText(address);
        cityField.setText(city);
        postalCodeField.setText(postalCode);
        countryField.setText(country);

        return true;
    }


    private void suggestRooms() {
        suggestedRoomList.getItems().clear();
        int adults = adultSpinner.getValue();

        availableRooms = DatabaseHelper.getAvailableRooms(adults);

        ObservableList<String> suggestions = FXCollections.observableArrayList();

        if (adults <= 2) {
            // Suggest Single, Deluxe, Penthouse rooms (capacity 2)
            for (Room r : availableRooms) {
                if (r.getRoomType() == RoomType.SINGLE || r.getRoomType() == RoomType.DELUXE || r.getRoomType() == RoomType.PENTHOUSE) {
                    suggestions.add("1 x " + capitalize(r.getRoomType().name().toLowerCase()) + " Room - $" + r.getPrice());
                }
            }
        } else if (adults <= 4) {
            // Suggest Double rooms (capacity 4)
            for (Room r : availableRooms) {
                if (r.getRoomType() == RoomType.DOUBLE) {
                    suggestions.add("1 x Double Room - $" + r.getPrice());
                }
            }
            // Optionally, suggest two single rooms if available
            long singleCount = availableRooms.stream().filter(r -> r.getRoomType() == RoomType.SINGLE).count();
            if (singleCount >= 2) {
                // Find price of single rooms to calculate total
                double singlePrice = availableRooms.stream()
                        .filter(r -> r.getRoomType() == RoomType.SINGLE)
                        .mapToDouble(Room::getPrice)
                        .min()
                        .orElse(0);
                suggestions.add("2 x Single Rooms - $" + String.format("%.2f", 2 * singlePrice));
            }
        } else {
            // More than 4 adults → prompt message or suggest multiple rooms manually
            suggestions.add("Multiple room booking required - please contact support.");
        }

        suggestedRoomList.setItems(suggestions);
        if (!suggestions.isEmpty()) suggestedRoomList.getSelectionModel().selectFirst();
    }


    private void availablerooms() {
        availableRoomList.getItems().clear();

        AllAvailableRooms = DatabaseHelper.getAllAvailableRooms();

        ObservableList<String> allRoomItems = FXCollections.observableArrayList();
        for (Room r : AllAvailableRooms) {
            allRoomItems.add("1 x " + capitalize(r.getRoomType().name().toLowerCase()) + " Room - $" + r.getPrice());
        }

        availableRoomList.setItems(allRoomItems);
        if (!allRoomItems.isEmpty()) availableRoomList.getSelectionModel().selectFirst();
    }

    private void generateBookingSummary() {
        StringBuilder summary = new StringBuilder();
        summary.append("Name: ").append(firstNameField.getText()).append(" ").append(lastNameField.getText()).append("\n");
        summary.append("Phone: ").append(phoneField.getText()).append("\n");
        summary.append("Check-In: ").append(checkInDate.getValue()).append("\n");
        summary.append("Check-Out: ").append(checkOutDate.getValue()).append("\n");
        summary.append("Adults: ").append(adultSpinner.getValue()).append(", Children: ").append(childrenSpinner.getValue()).append("\n");
        summary.append("Selected Room: ").append(suggestedRoomList.getSelectionModel().getSelectedItem()).append("\n");
        bookingSummary.setText(summary.toString());
    }

    private String capitalize(String str) {
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }

    @FXML
    private void showRulesPopup() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/fx/Hotel_Reservation_System/RulesAndRegulations.fxml"));
            Parent root = loader.load();
            Stage popupStage = new Stage();
            popupStage.setTitle("Rules & Regulations");
            popupStage.initModality(Modality.APPLICATION_MODAL);
            popupStage.setScene(new Scene(root));
            popupStage.setResizable(false);
            popupStage.showAndWait();
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to load Rules popup", e);
        }
    }
}
