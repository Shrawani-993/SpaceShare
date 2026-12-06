package com.spaceshare.dao;

import com.spaceshare.exception.ResourceUnavailableException;
import com.spaceshare.model.Booking;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;

public class BookingDAO {
    // Saves a booking if its resource is available and returns the new ID.
    public int addBooking(Booking booking)
            throws SQLException, ResourceUnavailableException {
        return create(booking);
    }

    // Saves a booking only if its resource is still free for that time.
    public int create(Booking booking)
            throws SQLException, ResourceUnavailableException {
        String lockSql = "SELECT resource_id FROM resources "
                + "WHERE resource_id = ? AND status = 'AVAILABLE' FOR UPDATE";
        String overlapSql = "SELECT booking_id FROM bookings WHERE resource_id = ? "
                + "AND booking_date = ? AND status = 'ACTIVE' "
                + "AND start_hour < ? AND start_hour + duration > ? LIMIT 1";
        String insertSql = "INSERT INTO bookings "
                + "(user_id, resource_id, booking_date, start_hour, duration, total_cost, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement lockStatement = connection.prepareStatement(lockSql)) {
                    lockStatement.setInt(1, booking.getResourceId());
                    try (ResultSet resourceRow = lockStatement.executeQuery()) {
                        if (!resourceRow.next()) {
                            throw new ResourceUnavailableException(
                                    "That resource does not exist or is not available.");
                        }
                    }
                }

                try (PreparedStatement overlapStatement =
                        connection.prepareStatement(overlapSql)) {
                    overlapStatement.setInt(1, booking.getResourceId());
                    overlapStatement.setDate(2, Date.valueOf(booking.getBookingDate()));
                    overlapStatement.setInt(3, booking.getStartHour() + booking.getDuration());
                    overlapStatement.setInt(4, booking.getStartHour());
                    try (ResultSet overlap = overlapStatement.executeQuery()) {
                        if (overlap.next()) {
                            throw new ResourceUnavailableException(
                                    "That resource is already booked during this time.");
                        }
                    }
                }

                int bookingId;
                try (PreparedStatement insertStatement = connection.prepareStatement(
                        insertSql, Statement.RETURN_GENERATED_KEYS)) {
                    insertStatement.setInt(1, booking.getUserId());
                    insertStatement.setInt(2, booking.getResourceId());
                    insertStatement.setDate(3, Date.valueOf(booking.getBookingDate()));
                    insertStatement.setInt(4, booking.getStartHour());
                    insertStatement.setInt(5, booking.getDuration());
                    insertStatement.setBigDecimal(6,
                            java.math.BigDecimal.valueOf(booking.getTotalCost()));
                    insertStatement.setString(7, booking.getStatus());
                    insertStatement.executeUpdate();
                    try (ResultSet keys = insertStatement.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("MySQL did not return a booking ID.");
                        }
                        bookingId = keys.getInt(1);
                    }
                }

                connection.commit();
                return bookingId;
            } catch (SQLException | ResourceUnavailableException exception) {
                connection.rollback();
                throw exception;
            }
        }
    }

    // Returns every booking ordered by booking date and ID.
    public ArrayList<Booking> getAllBookings() throws SQLException {
        ArrayList<Booking> bookings = new ArrayList<>();
        String sql = "SELECT booking_id, user_id, resource_id, booking_date, start_hour, "
                + "duration, total_cost, status FROM bookings "
                + "ORDER BY booking_date DESC, booking_id";
        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                bookings.add(mapBooking(results));
            }
        }
        return bookings;
    }

    // Returns all bookings made by one user, newest date first.
    public ArrayList<Booking> getBookingsByUser(int userId) throws SQLException {
        ArrayList<Booking> bookings = new ArrayList<>();
        String sql = "SELECT booking_id, user_id, resource_id, booking_date, start_hour, "
                + "duration, total_cost, status FROM bookings "
                + "WHERE user_id = ? ORDER BY booking_date DESC, start_hour";
        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    bookings.add(mapBooking(results));
                }
            }
        }
        return bookings;
    }

    // Returns all bookings made by one user, newest date first.
    public ArrayList<Booking> findByUserId(int userId) throws SQLException {
        return getBookingsByUser(userId);
    }

    // Marks a booking as CANCELLED and reports whether a row was updated.
    public boolean cancelBooking(int bookingId) throws SQLException {
        return updateStatus(bookingId, "CANCELLED");
    }

    // Changes a booking's status and reports whether a row was updated.
    public boolean updateStatus(int bookingId, String status) throws SQLException {
        String sql = "UPDATE bookings SET status = ? WHERE booking_id = ?";
        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            statement.setInt(2, bookingId);
            return statement.executeUpdate() > 0;
        }
    }

    // Returns false if an active booking overlaps the requested time slot.
    public boolean isSlotAvailable(int resourceId, LocalDate date,
            int startHour, int duration) throws SQLException {
        String sql = "SELECT booking_id FROM bookings WHERE resource_id = ? "
                + "AND booking_date = ? AND status = ? "
                + "AND start_hour < ? AND start_hour + duration > ? LIMIT 1";
        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, resourceId);
            statement.setDate(2, Date.valueOf(date));
            statement.setString(3, "ACTIVE");
            statement.setInt(4, startHour + duration);
            statement.setInt(5, startHour);
            try (ResultSet results = statement.executeQuery()) {
                return !results.next();
            }
        }
    }

    // Converts one bookings table row into a Booking object.
    private Booking mapBooking(ResultSet result) throws SQLException {
        return new Booking(result.getInt("booking_id"), result.getInt("user_id"),
                result.getInt("resource_id"), result.getDate("booking_date").toLocalDate(),
                result.getInt("start_hour"), result.getInt("duration"),
                result.getBigDecimal("total_cost").doubleValue(), result.getString("status"));
    }

}
