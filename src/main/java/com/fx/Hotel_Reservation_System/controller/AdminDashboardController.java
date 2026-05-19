

package com.fx.Hotel_Reservation_System.controller;

import com.fx.Hotel_Reservation_System.databses.DatabaseHelper;
import com.fx.Hotel_Reservation_System.models.Guest;
import com.fx.Hotel_Reservation_System.models.Reservation;
import com.fx.Hotel_Reservation_System.models.Room;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.io.IOException;

import java.time.LocalDate;
import java.util.List;
import java.util.logging.SimpleFormatter;

public class AdminDashboardController {

    private static final Logger logger = Logger.getLogger(AdminDashboardController.class.getName());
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


    @FXML private Label searchMessageLabel;
    @FXML private TabPane tabPane;
    @FXML private Tab cancelTab;
    // Booking tab controls (unchanged)
    @FXML private TextField guestCountField;
    @FXML private DatePicker checkInDatePicker, checkOutDatePicker;
    @FXML private TextField guestNameField, guestPhoneField;
    @FXML private Label bookingMessageLabel;

    // Search tab controls
    @FXML private TextField searchField;
    @FXML private TableView<ReservationDisplay> searchResultTable;
    @FXML private TableColumn<ReservationDisplay, String> colName, colPhone, colRoom, colCheckIn, colCheckOut;


    // Check-out tab controls
    @FXML private TextField checkoutPhoneField, discountField;
    @FXML private Label checkoutMessageLabel, feedbackReminderLabel,ErrorMessageLabel;
    @FXML private TableView<ReservationDisplay> checkoutResultTable;
    @FXML private TableColumn<ReservationDisplay, String> colCheckoutName, colCheckoutPhone, colCheckoutRoom, colCheckoutCheckIn, colCheckoutCheckOut;

    // Cancel/Modify tab controls
    @FXML private TextField cancelPhoneField;
    @FXML private Label cancelMessageLabel;

    @FXML private Spinner<Integer> modAdultSpinner, modChildrenSpinner;
    @FXML private DatePicker modCheckInDatePicker, modCheckOutDatePicker;
    @FXML private ComboBox<String> modRoomTypeCombo;

    @FXML private TextField modFirstNameField, modLastNameField, modPhoneField, modEmailField;
    @FXML private TextField modAddressField, modCityField, modPostalCodeField, modCountryField;
    @FXML private DatePicker modDobPicker;
    @FXML private TextArea modSpecialRequestsArea;

    private ReservationDisplay currentReservation;

    @FXML
    private void goToKioskBooking() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/fx/Hotel_Reservation_System/kiosk.fxml"));
            Parent root = loader.load();

            Stage popupStage = new Stage();
            popupStage.setTitle("Kiosk Booking");
            popupStage.setScene(new Scene(root));
            popupStage.setResizable(false);
            popupStage.initModality(Modality.APPLICATION_MODAL);
            popupStage.showAndWait();
            logger.info("Admin opened Kiosk Booking window.");
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Could not load kiosk.", e);
            showError("Could not open Kiosk.");
        }
    }


    @FXML
    private void handleSearchGuest() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) return;

        List<Reservation> reservations = DatabaseHelper.searchReservationsByGuest(query);
        ObservableList<ReservationDisplay> displayList = FXCollections.observableArrayList();

        for (Reservation r : reservations) {
            Guest guest = DatabaseHelper.getGuestById(r.getGuestID());
            Room room = DatabaseHelper.getRoomById(r.getRoomID());

            displayList.add(new ReservationDisplay(
                    r.getReservationID(),
                    r.getGuestID(),
                    guest != null ? guest.getName() : "Unknown",
                    guest != null ? guest.getPhoneNumber() : "Unknown",
                    room != null ? room.getRoomID() : 0,
                    r.getCheckInDate().toString(),
                    r.getCheckOutDate().toString(),
                    r.getStatus()
            ));
        }

        colName.setCellValueFactory(new PropertyValueFactory<>("guestName"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("guestPhone"));
        colRoom.setCellValueFactory(new PropertyValueFactory<>("room"));
        colCheckIn.setCellValueFactory(new PropertyValueFactory<>("checkInDate"));
        colCheckOut.setCellValueFactory(new PropertyValueFactory<>("checkOutDate"));

        searchResultTable.setItems(displayList);
        logger.info("Admin searched guests with query: " + query);

    }

    @FXML
    public void goToModifyBooking(ActionEvent event) {
        currentReservation = searchResultTable.getSelectionModel().getSelectedItem();
        if (currentReservation == null) {
            cancelMessageLabel.setText("Select a booking to modify.");
            return;
        }
        cancelMessageLabel.setText("");

        Reservation res = DatabaseHelper.getReservationById(currentReservation.getReservationID());
        Guest guest = DatabaseHelper.getGuestById(currentReservation.getGuestID());
        Room room = DatabaseHelper.getRoomById(currentReservation.getRoom());

        if (res == null || guest == null) {
            cancelMessageLabel.setText("Failed to load reservation or guest info.");
            return;
        }

        String[] nameParts = guest.getName().split(" ", 2);
        modFirstNameField.setText(nameParts.length > 0 ? nameParts[0] : "");
        modLastNameField.setText(nameParts.length > 1 ? nameParts[1] : "");
        modPhoneField.setText(guest.getPhoneNumber());
        modEmailField.setText(guest.getEmail() != null ? guest.getEmail() : "");
        modAddressField.setText(guest.getAddress() != null ? guest.getAddress() : "");
        modCityField.setText(guest.getCity() != null ? guest.getCity() : "");
        modPostalCodeField.setText(guest.getPostalCode() != null ? guest.getPostalCode() : "");
        modCountryField.setText(guest.getCountry() != null ? guest.getCountry() : "");
        modDobPicker.setValue(guest.getDob());
        modSpecialRequestsArea.setText(res.getSpecialRequests() != null ? res.getSpecialRequests() : "");
        modAdultSpinner.getValueFactory().setValue(res.getNumberOfGuests());
        modChildrenSpinner.getValueFactory().setValue(0);
        modCheckInDatePicker.setValue(res.getCheckInDate());
        modCheckOutDatePicker.setValue(res.getCheckOutDate());

        modRoomTypeCombo.setValue(room != null ? String.valueOf(room.getRoomType()) : null);
        logger.info("Admin opened modify booking for reservationID: " + currentReservation.getReservationID());
        tabPane.getSelectionModel().select(cancelTab);
    }

    @FXML
    public void handleModifyBooking(ActionEvent event) {
        if (currentReservation == null) {
            cancelMessageLabel.setText("Load a booking first.");
            return;
        }

        cancelMessageLabel.setText("");

        String firstName = modFirstNameField.getText().trim();
        String lastName = modLastNameField.getText().trim();
        String phone = modPhoneField.getText().trim();

        if (firstName.isEmpty() || lastName.isEmpty() || phone.isEmpty()) {
            cancelMessageLabel.setText("Name and phone are required.");
            return;
        }

        LocalDate checkIn = modCheckInDatePicker.getValue();
        LocalDate checkOut = modCheckOutDatePicker.getValue();
        if (checkIn == null || checkOut == null || !checkOut.isAfter(checkIn)) {
            cancelMessageLabel.setText("Invalid check-in/check-out dates.");
            return;
        }

        int adults = modAdultSpinner.getValue();
        int children = modChildrenSpinner.getValue();
        String roomType = modRoomTypeCombo.getValue();

        if (roomType == null || roomType.isEmpty()) {
            cancelMessageLabel.setText("Select a room type.");
            return;
        }

        Guest guest = DatabaseHelper.getGuestById(currentReservation.getGuestID());
        Reservation res = DatabaseHelper.getReservationById(currentReservation.getReservationID());

        if (guest == null || res == null) {
            cancelMessageLabel.setText("Failed to retrieve guest or reservation.");
            return;
        }

        guest.setName(firstName + " " + lastName);
        guest.setPhoneNumber(phone);
        guest.setEmail(modEmailField.getText().trim());
        guest.setAddress(modAddressField.getText().trim());
        guest.setCity(modCityField.getText().trim());
        guest.setPostalCode(modPostalCodeField.getText().trim());
        guest.setCountry(modCountryField.getText().trim());
        guest.setDob(modDobPicker.getValue());

        boolean guestUpdated = DatabaseHelper.updateGuest(guest);
        if (!guestUpdated) {
            cancelMessageLabel.setText("Failed to update guest info.");
            return;
        }

        res.setCheckInDate(checkIn);
        res.setCheckOutDate(checkOut);
        res.setNumberOfGuests(adults + children);
        res.setSpecialRequests(modSpecialRequestsArea.getText().trim());

        List<Room> availableRooms = DatabaseHelper.getAvailableRooms(adults + children);
        Room assignedRoom = null;
        for (Room r : availableRooms) {
            if (r.getRoomType().equals(roomType)) {
                assignedRoom = r;
                break;
            }
        }

        if (assignedRoom == null) {
            cancelMessageLabel.setText("No available rooms matching the selected type.");
            return;
        }

        res.setRoomID(assignedRoom.getRoomID());

        boolean resUpdated = DatabaseHelper.updateReservation(res);
        if (!resUpdated) {
            cancelMessageLabel.setText("Failed to update reservation.");
            return;
        }

        cancelMessageLabel.setText("Booking modified successfully.");
        logger.info("Admin modified booking for reservationID: " + currentReservation.getReservationID());
        handleSearchGuest();
    }

    @FXML
    public void handleCancelBooking(ActionEvent event) {
        if (currentReservation == null) {
            cancelMessageLabel.setText("Load a booking first.");
            return;
        }


        boolean cancelled = DatabaseHelper.cancelReservation(currentReservation.getReservationID());
        DatabaseHelper.updateRoomStatus(currentReservation.getRoom(),"Available");
        if (cancelled) {
            cancelMessageLabel.setText("Booking cancelled successfully.");
            currentReservation = null;
            logger.info("Admin cancelled booking for reservationID: " + currentReservation.getReservationID());
            clearModifyCancelFields();
            handleSearchGuest();
        } else {
            cancelMessageLabel.setText("Failed to cancel booking.");
        }
    }

    private void clearModifyCancelFields() {
        modFirstNameField.clear();
        modLastNameField.clear();
        modPhoneField.clear();
        modEmailField.clear();
        modAddressField.clear();
        modCityField.clear();
        modPostalCodeField.clear();
        modCountryField.clear();
        modDobPicker.setValue(null);
        modSpecialRequestsArea.clear();
        modAdultSpinner.getValueFactory().setValue(1);
        modChildrenSpinner.getValueFactory().setValue(0);
        modCheckInDatePicker.setValue(null);
        modCheckOutDatePicker.setValue(null);
        modRoomTypeCombo.setValue(null);
        cancelPhoneField.clear();
    }

    @FXML
    public void initialize() {
        // When user selects a row in the search tab table
        searchResultTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                checkoutPhoneField.setText(newSel.getGuestPhone());
            }
        });

        // When user selects a row in the checkout tab table
        checkoutResultTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                checkoutPhoneField.setText(newSel.getGuestPhone());
            }
        });
    }


    public void handleCheckout(ActionEvent actionEvent) {



        String phone = checkoutPhoneField.getText();

        if (phone == null || phone.trim().isEmpty()) {
            ErrorMessageLabel.setText("Enter phone number first");
            return;
        }

        Integer reservationId = DatabaseHelper.getReservationIdByPhone(phone);

        if (reservationId == null) {
            ErrorMessageLabel.setText("Phone number does not belong to any reservation");
            return;
        }

        boolean isCheckedOut = DatabaseHelper.checkOutReservation(reservationId);

        if (isCheckedOut) {
            int room = DatabaseHelper.getRoomIdByReservationId(reservationId);
            DatabaseHelper.updateRoomStatus(room,"Available");
            double discount = 0.0;
            try {
                String discountText = discountField.getText();
                if (discountText != null && !discountText.trim().isEmpty()) {
                    discount = Double.parseDouble(discountText.trim());
                }
            } catch (NumberFormatException e) {
                ErrorMessageLabel.setText("Invalid discount value. Using 0.0 by default.");
            }

            DatabaseHelper.generateBillForReservation(reservationId, discount);
            checkoutMessageLabel.setText("Checkout successful and bill is ready.");
            logger.info("Admin checked out reservationID: " + reservationId + " with discount: " + discount);
            feedbackReminderLabel.setText("Remind guest to leave feedback using the KIOSK!");
        } else {
            ErrorMessageLabel.setText("Checkout unsuccessful.");
        }
    }


    public void handleViewBill(ActionEvent actionEvent) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/fx/Hotel_Reservation_System/BILL.fxml"));
                Parent root = loader.load();

                BillController controller = loader.getController();
                String phone = checkoutPhoneField.getText();
                int reservationId = DatabaseHelper.getReservationIdByPhone(phone);

                controller.setReservationId(reservationId);

                Stage stage = new Stage();
                stage.setTitle("Guest Bill");
                stage.setScene(new Scene(root));
                stage.show();
                logger.info("Admin viewed bill for reservationID: " + reservationId);


            } catch (IOException e) {
                e.printStackTrace();
                ErrorMessageLabel.setText("Could not load bill window.");
            }





    }
    public void handleDeleteBooking(ActionEvent actionEvent) {

        if (currentReservation == null) {
            searchMessageLabel.setText("Select a booking first.");
            return;
        }


        boolean deleted = DatabaseHelper.deleteReservationById(currentReservation.getReservationID());
        DatabaseHelper.updateRoomStatus(currentReservation.getRoom(),"Available");
        if (deleted) {
            searchMessageLabel.setText("Booking deleted successfully.");
            currentReservation = null;
            logger.info("Admin deleted booking for reservationID: " + currentReservation.getReservationID());

            handleSearchGuest();
        } else {
            searchMessageLabel.setText("Failed to delete booking.");
        }




    }

    public void searchCheckout(ActionEvent actionEvent) {

        String query = checkoutPhoneField.getText().trim();
        if (query.isEmpty()) return;

        List<Reservation> reservations = DatabaseHelper.searchReservationsByGuest(query);
        ObservableList<ReservationDisplay> displayList = FXCollections.observableArrayList();

        for (Reservation r : reservations) {
            Guest guest = DatabaseHelper.getGuestById(r.getGuestID());
            Room room = DatabaseHelper.getRoomById(r.getRoomID());

            displayList.add(new ReservationDisplay(
                    r.getReservationID(),
                    r.getGuestID(),
                    guest != null ? guest.getName() : "Unknown",
                    guest != null ? guest.getPhoneNumber() : "Unknown",
                    room != null ? room.getRoomID() : 0,
                    r.getCheckInDate().toString(),
                    r.getCheckOutDate().toString(),
                    r.getStatus()
            ));
        }

        colCheckoutName.setCellValueFactory(new PropertyValueFactory<>("guestName"));
        colCheckoutPhone.setCellValueFactory(new PropertyValueFactory<>("guestPhone"));
        colCheckoutRoom.setCellValueFactory(new PropertyValueFactory<>("room"));
        colCheckoutCheckIn.setCellValueFactory(new PropertyValueFactory<>("checkInDate"));
        colCheckoutCheckOut.setCellValueFactory(new PropertyValueFactory<>("checkOutDate"));

        checkoutResultTable.setItems(displayList);
        logger.info("Admin searched checkout guests with query: " + query);


    }

    public static class ReservationDisplay {
        private final int reservationID;
        private final int guestID;
        private final String guestName;
        private final String guestPhone;
        private final int room;
        private final String checkInDate;
        private final String checkOutDate;

        public ReservationDisplay(int reservationID, int guestID, String guestName, String guestPhone, int room, String checkInDate, String checkOutDate, String status) {
            this.reservationID = reservationID;
            this.guestID = guestID;
            this.guestName = guestName;
            this.guestPhone = guestPhone;
            this.room = room;
            this.checkInDate = checkInDate;
            this.checkOutDate = checkOutDate;
        }

        public int getReservationID() { return reservationID; }
        public int getGuestID() { return guestID; }
        public String getGuestName() { return guestName; }
        public String getGuestPhone() { return guestPhone; }
        public int getRoom() { return room; }
        public String getCheckInDate() { return checkInDate; }
        public String getCheckOutDate() { return checkOutDate; }


    }


    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.showAndWait();
    }

}
