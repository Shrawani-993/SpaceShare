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
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;

public class BookingService {
    private final UserDAO userDAO;
    private final ResourceDAO resourceDAO;
    private final BookingDAO bookingDAO;

    // Connects the booking rules to their database access classes.
    public BookingService(UserDAO userDAO, ResourceDAO resourceDAO, BookingDAO bookingDAO) {
        this.userDAO = userDAO;
        this.resourceDAO = resourceDAO;
        this.bookingDAO = bookingDAO;
    }

    // Books a resource by IDs after finding both database records.
    public Booking createBooking(int userId, int resourceId, LocalDate date,
            int startHour, int duration)
            throws SQLException, UserNotFoundException, ResourceUnavailableException,
            InvalidBookingException {
        User user = userDAO.findById(userId);
        if (user == null) {
            throw new UserNotFoundException("No user has ID " + userId + ".");
        }

        Resource resource = resourceDAO.findById(resourceId);
        if (resource == null) {
            throw new ResourceUnavailableException("No resource has ID " + resourceId + ".");
        }
        return createBooking(user, resource, date, startHour, duration);
    }

    // Books the given resource and uses its price calculation method.
    public Booking createBooking(User user, Resource resource, LocalDate date,
            int startHour, int duration)
            throws SQLException, UserNotFoundException, ResourceUnavailableException,
            InvalidBookingException {
        if (user == null) {
            throw new UserNotFoundException("A registered user is required.");
        }
        if (resource == null) {
            throw new ResourceUnavailableException("A resource must be selected.");
        }
        if (date == null || date.isBefore(LocalDate.now())) {
            throw new InvalidBookingException("Choose today or a future date.");
        }
        if (startHour < 0 || startHour > 23) {
            throw new InvalidBookingException("Start hour must be between 0 and 23.");
        }
        if (duration < 1 || duration > 24 || startHour + duration > 24) {
            throw new InvalidBookingException(
                    "Duration must be positive and the booking must end by midnight.");
        }
        if (!"AVAILABLE".equalsIgnoreCase(resource.getStatus())) {
            throw new ResourceUnavailableException("That resource is not available.");
        }

        BigDecimal totalCost = resource.calculateCost(duration);
        Booking booking = new Booking(0, user.getUserId(), resource.getResourceId(),
                date, startHour, duration, totalCost, "ACTIVE");
        int bookingId = bookingDAO.create(booking);
        return new Booking(bookingId, user.getUserId(), resource.getResourceId(),
                date, startHour, duration, totalCost, "ACTIVE");
    }
}
