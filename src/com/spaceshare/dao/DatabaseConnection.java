package com.spaceshare.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConnection {
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/spaceshare?serverTimezone=UTC";

    // Prevents this utility class from being instantiated.
    private DatabaseConnection() {
    }

    // Opens a MySQL connection using environment settings or local defaults.
    public static Connection getConnection() throws SQLException {
        String url = settingOrDefault("SPACESHARE_DB_URL", DEFAULT_URL);
        String username = settingOrDefault("SPACESHARE_DB_USER", "root");
        String password = settingOrDefault("SPACESHARE_DB_PASSWORD", "");
        return DriverManager.getConnection(url, username, password);
    }

    // Returns an environment setting unless it is missing or blank.
    private static String settingOrDefault(String name, String defaultValue) {
        String value = System.getenv(name);
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        return value;
    }
}
