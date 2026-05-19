
package com.fx.Hotel_Reservation_System.models;

public class Billing {
    private int billID;
    private int reservationID;
    private double amount;
    private double tax;
    private double discount;
    private double totalAmount;

    public Billing() {
    }

    public Billing(int billID, int reservationID, double totalAmount, double discount, double tax, double amount) {
        this.billID = billID;
        this.reservationID = reservationID;
        this.amount = amount;
        this.tax = tax;
        this.discount = discount;
        this.totalAmount = totalAmount;
    }

    // Getters and Setters
    public int getBillID() {
        return billID;
    }

    public void setBillID(int billID) {
        this.billID = billID;
    }

    public int getReservationID() {
        return reservationID;
    }

    public void setReservationID(int reservationID) {
        this.reservationID = reservationID;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public double getTax() {
        return tax;
    }

    public void setTax(double tax) {
        this.tax = tax;
    }

    public double getDiscount() {
        return discount;
    }

    public void setDiscount(double discount) {
        this.discount = discount;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }
}
