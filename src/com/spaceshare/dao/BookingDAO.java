package com.spaceshare.dao;

import com.spaceshare.exception.ResourceUnavailableException;
import com.spaceshare.model.Booking;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class BookingDAO {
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

        try (Connection connection = DatabaseConnection.getConnection()) {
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
                    insertStatement.setBigDecimal(6, booking.getTotalCost());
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

    // Returns all bookings made by one user, newest date first.
    public ArrayList<Booking> findByUserId(int userId) throws SQLException {
        ArrayList<Booking> bookings = new ArrayList<>();
        String sql = "SELECT booking_id, user_id, resource_id, booking_date, start_hour, "
                + "duration, total_cost, status FROM bookings "
                + "WHERE user_id = ? ORDER BY booking_date DESC, start_hour";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    bookings.add(new Booking(results.getInt("booking_id"),
                            results.getInt("user_id"), results.getInt("resource_id"),
                            results.getDate("booking_date").toLocalDate(),
                            results.getInt("start_hour"), results.getInt("duration"),
                            results.getBigDecimal("total_cost"), results.getString("status")));
                }
            }
        }
        return bookings;
    }
}
