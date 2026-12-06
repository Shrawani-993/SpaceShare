package com.spaceshare.dao;

import com.spaceshare.model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class UserDAO {
    // Saves a new user and returns the ID created by MySQL.
    public int addUser(User user) throws SQLException {
        String sql = "INSERT INTO users (name, email, membership) VALUES (?, ?, ?)";
        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, user.getName());
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getMembership());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
                throw new SQLException("MySQL did not return a user ID.");
            }
        }
    }

    // Keeps the original method name working for existing application code.
    public int create(User user) throws SQLException {
        return addUser(user);
    }

    // Finds one user by ID or returns null when no user matches.
    public User getUserById(int userId) throws SQLException {
        String sql = "SELECT user_id, name, email, membership FROM users WHERE user_id = ?";
        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet results = statement.executeQuery()) {
                if (results.next()) {
                    return mapUser(results);
                }
            }
        }
        return null;
    }

    // Finds one user by ID or returns null when no user matches.
    public User findById(int userId) throws SQLException {
        return getUserById(userId);
    }

    // Returns every registered user in ID order.
    public ArrayList<User> getAllUsers() throws SQLException {
        ArrayList<User> users = new ArrayList<>();
        String sql = "SELECT user_id, name, email, membership FROM users ORDER BY user_id";
        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                users.add(mapUser(results));
            }
        }
        return users;
    }

    // Keeps the original method name working for existing application code.
    public ArrayList<User> findAll() throws SQLException {
        return getAllUsers();
    }

    // Converts one users table row into a User object.
    private User mapUser(ResultSet result) throws SQLException {
        return new User(result.getInt("user_id"), result.getString("name"),
                result.getString("email"), result.getString("membership"));
    }
}
