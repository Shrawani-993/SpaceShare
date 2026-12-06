package com.spaceshare.service;

import com.spaceshare.model.Booking;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class ReceiptFileService {
    // Writes a plain-text receipt and returns its file path.
    public Path saveReceipt(Booking booking) throws IOException {
        Path receiptFolder = Paths.get("receipts");
        Files.createDirectories(receiptFolder);
        Path receiptPath = receiptFolder.resolve("booking_" + booking.getBookingId() + ".txt");
        String receipt = "SpaceShare booking receipt\n"
                + "Booking ID: " + booking.getBookingId() + "\n"
                + "User ID: " + booking.getUserId() + "\n"
                + "Resource ID: " + booking.getResourceId() + "\n"
                + "Date: " + booking.getBookingDate() + "\n"
                + "Start hour: " + booking.getStartHour() + "\n"
                + "Duration: " + booking.getDuration() + " hour(s)\n"
                + "Total cost: $" + booking.getTotalCost() + "\n"
                + "Status: " + booking.getStatus() + "\n";
        Files.writeString(receiptPath, receipt, StandardCharsets.UTF_8);
        return receiptPath;
    }
}
