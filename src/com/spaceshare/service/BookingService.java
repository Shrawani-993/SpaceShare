package com.spaceshare.service;

import com.spaceshare.dao.BookingDAO;
import com.spaceshare.dao.ResourceDAO;
import com.spaceshare.dao.UserDAO;
import com.spaceshare.exception.InvalidBookingException;
import com.spaceshare.exception.ResourceUnavailableException;
import com.spaceshare.exception.UserNotFoundException;
import com.spaceshare.model.Booking;
import com.spaceshare.model.Resource;
import com.spaceshare.model.User;
import java.sql.SQLException;
import java.time.LocalDate;

public class BookingService {
    private final UserDAO userDAO;
    private final ResourceDAO resourceDAO;
    private final BookingDAO bookingDAO;

    // Connects booking rules to their database access classes.
    public BookingService(UserDAO userDAO, ResourceDAO resourceDAO, BookingDAO bookingDAO) {
        this.userDAO = userDAO;
        this.resourceDAO = resourceDAO;
        this.bookingDAO = bookingDAO;
    }

    // Validates, prices, checks, and saves a booking for the given IDs.
    public synchronized Booking bookResource(int userId, int resourceId, LocalDate date,
            int startHour, int duration)
            throws SQLException, InvalidBookingException, ResourceUnavailableException,
            UserNotFoundException {
        validateBooking(date, startHour, duration);

        User user = userDAO.getUserById(userId);
        if (user == null) {
            throw new UserNotFoundException("No user has ID " + userId + ".");
        }

        Resource resource = resourceDAO.getResourceById(resourceId);
        if (resource == null || !"AVAILABLE".equalsIgnoreCase(resource.getStatus())) {
            throw new ResourceUnavailableException("That resource is not available.");
        }
        if (!bookingDAO.isSlotAvailable(resourceId, date, startHour, duration)) {
            throw new ResourceUnavailableException(
                    "That resource is already booked during this time.");
        }

        double discountedCost = resource.calculateCost(duration) * (1.0 - user.getDiscount());
        double totalCost = Math.round(discountedCost * 100.0) / 100.0;
        Booking booking = new Booking(0, userId, resourceId, date, startHour,
                duration, totalCost, "ACTIVE");
        int bookingId = bookingDAO.addBooking(booking);
        return new Booking(bookingId, userId, resourceId, date, startHour,
                duration, totalCost, "ACTIVE");
    }

    // Keeps the original method signature working for existing callers.
    public Booking createBooking(int userId, int resourceId, LocalDate date,
            int startHour, int duration)
            throws SQLException, InvalidBookingException, ResourceUnavailableException,
            UserNotFoundException {
        return bookResource(userId, resourceId, date, startHour, duration);
    }

    // Keeps the original object-based method working by looking records up again.
    public Booking createBooking(User user, Resource resource, LocalDate date,
            int startHour, int duration)
            throws SQLException, InvalidBookingException, ResourceUnavailableException,
            UserNotFoundException {
        if (user == null) {
            throw new UserNotFoundException("A registered user is required.");
        }
        if (resource == null) {
            throw new ResourceUnavailableException("A resource must be selected.");
        }
        return bookResource(user.getUserId(), resource.getResourceId(),
                date, startHour, duration);
    }

    // Cancels a booking and returns whether its row was updated.
    public boolean cancelBooking(int bookingId) throws SQLException {
        return bookingDAO.cancelBooking(bookingId);
    }

    // Rejects dates and time values that do not meet the booking rules.
    private void validateBooking(LocalDate date, int startHour, int duration)
            throws InvalidBookingException {
        if (date == null || date.isBefore(LocalDate.now())) {
            throw new InvalidBookingException("Choose today or a future date.");
        }
        if (startHour < 0 || startHour > 23) {
            throw new InvalidBookingException("Start hour must be between 0 and 23.");
        }
        if (duration < 1 || duration > 8) {
            throw new InvalidBookingException("Duration must be between 1 and 8 hours.");
        }
    }
}
