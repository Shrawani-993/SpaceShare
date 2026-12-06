package com.spaceshare.main;

import com.spaceshare.dao.DBConnection;
import java.sql.Connection;
import java.sql.SQLException;

public class ConnectionTest {
    // Connects to MySQL once and reports whether the connection worked.
    public static void main(String[] args) {
        try (Connection connection = DBConnection.getConnection()) {
            if (connection.isValid(2)) {
                System.out.println("Connected!");
            } else {
                System.out.println("Connection failed: the connection is not valid.");
            }
        } catch (SQLException exception) {
            System.out.println("Connection failed: " + exception.getMessage());
        }
    }
}
