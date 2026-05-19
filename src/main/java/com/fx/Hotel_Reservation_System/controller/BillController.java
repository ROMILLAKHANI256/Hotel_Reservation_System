

package com.fx.Hotel_Reservation_System.controller;

import com.fx.Hotel_Reservation_System.models.Billing;
import com.fx.Hotel_Reservation_System.models.Reservation;
import com.fx.Hotel_Reservation_System.models.Guest;
import com.fx.Hotel_Reservation_System.databses.DatabaseHelper;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import java.time.format.DateTimeFormatter;



public class BillController {

    @FXML private Label guestNameLabel, roomNumberLabel, checkInLabel, checkOutLabel, numNightsLabel;
    @FXML private Label roomChargesLabel, taxesLabel, discountLabel, totalAmountLabel;

    // Inside the class
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MMM dd, yyyy");


    private int reservationId;

    public void setReservationId(int reservationId) {
        this.reservationId = reservationId;
        loadBillData();
    }

    private void loadBillData() {
        Billing bill = DatabaseHelper.getBillByReservationId(reservationId);
        Reservation reservation = DatabaseHelper.getReservationById(reservationId);
        Guest guest = DatabaseHelper.getGuestIdByReservationId(reservationId);
        int room = DatabaseHelper.getRoomIdByReservationId(reservationId);

        guestNameLabel.setText(guest.getName());
        roomNumberLabel.setText(String.valueOf(room));
        checkInLabel.setText(reservation.getCheckInDate().format(DATE_FORMATTER));
        checkOutLabel.setText(reservation.getCheckOutDate().format(DATE_FORMATTER));

        long nights = DatabaseHelper.calculateNights(reservation.getCheckInDate(), reservation.getCheckOutDate());
        numNightsLabel.setText(String.valueOf(nights));

        roomChargesLabel.setText(String.format("$%.2f", bill.getAmount()));
        taxesLabel.setText(String.format("$%.2f", bill.getTax()));
        discountLabel.setText(String.format("$%.2f", bill.getDiscount()));
        totalAmountLabel.setText(String.format("$%.2f", bill.getTotalAmount()));
    }

    @FXML
    public void handleCloseBill() {
        Stage stage = (Stage) guestNameLabel.getScene().getWindow();
        stage.close();
    }
}
