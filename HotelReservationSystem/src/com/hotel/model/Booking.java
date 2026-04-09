package com.hotel.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Booking {
    public enum Status { CONFIRMED, CANCELLED, CHECKED_IN, CHECKED_OUT }
    public enum PaymentMethod { CREDIT_CARD, DEBIT_CARD, CASH, UPI }
    public enum PaymentStatus { PENDING, PAID, REFUNDED }

    private String bookingId;
    private Guest guest;
    private Room room;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private Status status;
    private PaymentMethod paymentMethod;
    private PaymentStatus paymentStatus;
    private double totalAmount;
    private double taxAmount;
    private String bookedOn;
    private int guests;

    private static int counter = 1;

    public Booking(Guest guest, Room room, LocalDate checkIn, LocalDate checkOut,
                   PaymentMethod paymentMethod, int guests) {
        this.bookingId     = String.format("BKG%05d", counter++);
        this.guest         = guest;
        this.room          = room;
        this.checkIn       = checkIn;
        this.checkOut      = checkOut;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = PaymentStatus.PAID;
        this.status        = Status.CONFIRMED;
        this.guests        = guests;
        this.bookedOn      = LocalDate.now().toString();
        long nights        = ChronoUnit.DAYS.between(checkIn, checkOut);
        double base        = nights * room.getPricePerNight();
        this.taxAmount     = base * 0.18;
        this.totalAmount   = base + taxAmount;
    }

    public Booking(String bookingId, Guest guest, Room room, LocalDate checkIn, LocalDate checkOut,
                   Status status, PaymentMethod paymentMethod, PaymentStatus paymentStatus,
                   double totalAmount, double taxAmount, String bookedOn, int guests) {
        this.bookingId     = bookingId;
        this.guest         = guest;
        this.room          = room;
        this.checkIn       = checkIn;
        this.checkOut      = checkOut;
        this.status        = status;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
        this.totalAmount   = totalAmount;
        this.taxAmount     = taxAmount;
        this.bookedOn      = bookedOn;
        this.guests        = guests;
    }

    public long getNights() { return ChronoUnit.DAYS.between(checkIn, checkOut); }

    public String getBookingId()       { return bookingId; }
    public Guest getGuest()            { return guest; }
    public Room getRoom()              { return room; }
    public LocalDate getCheckIn()      { return checkIn; }
    public LocalDate getCheckOut()     { return checkOut; }
    public Status getStatus()          { return status; }
    public void setStatus(Status s)    { this.status = s; }
    public PaymentMethod getPaymentMethod()    { return paymentMethod; }
    public PaymentStatus getPaymentStatus()    { return paymentStatus; }
    public void setPaymentStatus(PaymentStatus ps) { this.paymentStatus = ps; }
    public double getTotalAmount()     { return totalAmount; }
    public double getTaxAmount()       { return taxAmount; }
    public String getBookedOn()        { return bookedOn; }
    public int getGuests()             { return guests; }

    public String getStatusIcon() {
        return switch (status) {
            case CONFIRMED   -> "✅";
            case CANCELLED   -> "❌";
            case CHECKED_IN  -> "🏨";
            case CHECKED_OUT -> "🚪";
        };
    }
}
