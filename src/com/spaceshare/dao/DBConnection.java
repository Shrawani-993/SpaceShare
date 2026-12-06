package com.spaceshare.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/spaceshare";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    // Prevents this utility class from being instantiated.
    private DBConnection() {
    }

    // Opens a connection to the SpaceShare MySQL database.
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
