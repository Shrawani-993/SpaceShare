package com.spaceshare.service;

import com.spaceshare.dao.BookingDAO;
import com.spaceshare.model.Booking;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.ArrayList;

public class ReportService {
    private final BookingDAO bookingDAO;

    // Connects the report writer to the booking database access class.
    public ReportService(BookingDAO bookingDAO) {
        this.bookingDAO = bookingDAO;
    }

    // Writes every booking to report.txt and reports any file or database error.
    public void generateReport() {
        BufferedWriter writer = null;
        boolean reportWritten = false;
        try {
            ArrayList<Booking> bookings = bookingDAO.getAllBookings();
            writer = Files.newBufferedWriter(
                    Path.of("report.txt"), StandardCharsets.UTF_8);
            writer.write("SpaceShare Booking Report");
            writer.newLine();
            writer.newLine();
            for (Booking booking : bookings) {
                writer.write("Booking ID: " + booking.getBookingId()
                        + " | User ID: " + booking.getUserId()
                        + " | Resource ID: " + booking.getResourceId()
                        + " | Date: " + booking.getBookingDate()
                        + " | Start hour: " + booking.getStartHour()
                        + " | Duration: " + booking.getDuration()
                        + " | Total cost: " + booking.getTotalCost()
                        + " | Status: " + booking.getStatus());
                writer.newLine();
            }
            reportWritten = true;
        } catch (SQLException | IOException exception) {
            System.err.println("Could not write booking report: " + exception.getMessage());
        } finally {
            if (writer != null) {
                try {
                    writer.close();
                } catch (IOException exception) {
                    reportWritten = false;
                    System.err.println("Could not close report.txt: "
                            + exception.getMessage());
                }
            }
        }
        if (reportWritten) {
            System.out.println("Booking report saved to report.txt.");
        }
    }
}
