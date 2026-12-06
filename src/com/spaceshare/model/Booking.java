package com.spaceshare.model;

import java.time.LocalDate;

public class Booking implements Payable {
    private final int bookingId;
    private final int userId;
    private final int resourceId;
    private final LocalDate bookingDate;
    private final int startHour;
    private final int duration;
    private final double totalCost;
    private final String status;

    // Stores all details for one resource booking.
    public Booking(int bookingId, int userId, int resourceId, LocalDate bookingDate,
            int startHour, int duration, double totalCost, String status) {
        this.bookingId = bookingId;
        this.userId = userId;
        this.resourceId = resourceId;
        this.bookingDate = bookingDate;
        this.startHour = startHour;
        this.duration = duration;
        this.totalCost = totalCost;
        this.status = status;
    }

    // Returns this booking's database ID.
    public int getBookingId() {
        return bookingId;
    }

    // Returns the ID of the user who made this booking.
    public int getUserId() {
        return userId;
    }

    // Returns the ID of the booked resource.
    public int getResourceId() {
        return resourceId;
    }

    // Returns the date of this booking.
    public LocalDate getBookingDate() {
        return bookingDate;
    }

    // Returns the booking's start hour in 24-hour time.
    public int getStartHour() {
        return startHour;
    }

    // Returns the number of hours in this booking.
    public int getDuration() {
        return duration;
    }

    // Returns the calculated booking price.
    public double getTotalCost() {
        return totalCost;
    }

    // Returns the amount due for this booking.
    @Override
    public double getAmount() {
        return totalCost;
    }

    // Returns this booking's current status.
    public String getStatus() {
        return status;
    }
}
