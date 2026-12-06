package com.spaceshare.service;

import com.spaceshare.dao.BookingDAO;
import com.spaceshare.model.Booking;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class BookingExpiryThread extends Thread {
    private static final long CHECK_INTERVAL_MILLIS = 30_000L;
    private final BookingDAO bookingDAO;
    private volatile boolean running = true;

    // Creates the expiry thread and gives it its database access object.
    @SuppressWarnings("this-escape")
    public BookingExpiryThread(BookingDAO bookingDAO) {
        super("spaceshare-booking-expiry");
        this.bookingDAO = bookingDAO;
        setDaemon(true);
    }

    // Creates an expiry thread with the standard booking DAO.
    public BookingExpiryThread() {
        this(new BookingDAO());
    }

    // Checks for expired bookings every thirty seconds until stopped.
    @Override
    public void run() {
        while (running) {
            try {
                Thread.sleep(CHECK_INTERVAL_MILLIS);
                if (running) {
                    completeExpiredBookings();
                }
            } catch (InterruptedException exception) {
                if (running) {
                    Thread.currentThread().interrupt();
                    System.err.println("Booking expiry thread was interrupted.");
                }
                return;
            }
        }
    }

    // Marks active bookings completed when their end time has passed.
    private void completeExpiredBookings() {
        try {
            LocalDateTime now = LocalDateTime.now();
            ArrayList<Booking> bookings = bookingDAO.getAllBookings();
            for (Booking booking : bookings) {
                LocalDateTime endTime = booking.getBookingDate().atStartOfDay()
                        .plusHours(booking.getStartHour())
                        .plusHours(booking.getDuration());
                if ("ACTIVE".equalsIgnoreCase(booking.getStatus())
                        && !endTime.isAfter(now)
                        && bookingDAO.updateStatus(booking.getBookingId(), "COMPLETED")) {
                    System.out.println("Booking " + booking.getBookingId()
                            + " marked COMPLETED.");
                }
            }
        } catch (SQLException exception) {
            System.err.println("Could not check expired bookings: " + exception.getMessage());
        }
    }

    // Signals the thread to stop and wakes it if it is sleeping.
    public void stopRunning() {
        running = false;
        interrupt();
    }
}
