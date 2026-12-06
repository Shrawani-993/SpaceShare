package com.spaceshare.dao;

import com.spaceshare.model.ConferenceHall;
import com.spaceshare.model.Desk;
import com.spaceshare.model.GeneralResource;
import com.spaceshare.model.MeetingRoom;
import com.spaceshare.model.Resource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;

public class ResourceDAO {
    // Saves a resource and returns the ID created by MySQL.
    public int addResource(Resource resource) throws SQLException {
        String sql = "INSERT INTO resources "
                + "(name, type, capacity, hourly_rate, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, resource.getName());
            statement.setString(2, resource.getType());
            statement.setInt(3, resource.getCapacity());
            statement.setBigDecimal(4, BigDecimal.valueOf(resource.getHourlyRate()));
            statement.setString(5, resource.getStatus());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
                throw new SQLException("MySQL did not return a resource ID.");
            }
        }
    }

    // Returns every resource in database ID order.
    public ArrayList<Resource> getAllResources() throws SQLException {
        ArrayList<Resource> resources = new ArrayList<>();
        String sql = "SELECT resource_id, name, type, capacity, hourly_rate, status "
                + "FROM resources ORDER BY resource_id";
        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                resources.add(mapResource(results));
            }
        }
        return resources;
    }

    // Finds a resource by ID or returns null when no resource matches.
    public Resource getResourceById(int resourceId) throws SQLException {
        String sql = "SELECT resource_id, name, type, capacity, hourly_rate, status "
                + "FROM resources WHERE resource_id = ?";
        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, resourceId);
            try (ResultSet results = statement.executeQuery()) {
                if (results.next()) {
                    return mapResource(results);
                }
            }
        }
        return null;
    }

    // Finds resources whose type matches the supplied value.
    public ArrayList<Resource> search(String type) throws SQLException {
        ArrayList<Resource> resources = new ArrayList<>();
        String sql = "SELECT resource_id, name, type, capacity, hourly_rate, status "
                + "FROM resources WHERE UPPER(type) = UPPER(?) ORDER BY resource_id";
        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, type);
            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    resources.add(mapResource(results));
                }
            }
        }
        return resources;
    }

    // Finds resources with capacity at least as large as the supplied minimum.
    public ArrayList<Resource> search(int minCapacity) throws SQLException {
        ArrayList<Resource> resources = new ArrayList<>();
        String sql = "SELECT resource_id, name, type, capacity, hourly_rate, status "
                + "FROM resources WHERE capacity >= ? ORDER BY resource_id";
        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, minCapacity);
            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    resources.add(mapResource(results));
                }
            }
        }
        return resources;
    }

    // Returns resources whose database status is AVAILABLE.
    public ArrayList<Resource> findAvailable() throws SQLException {
        ArrayList<Resource> resources = new ArrayList<>();
        String sql = "SELECT resource_id, name, type, capacity, hourly_rate, status "
                + "FROM resources WHERE status = ? ORDER BY resource_id";
        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "AVAILABLE");
            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    resources.add(mapResource(results));
                }
            }
        }
        return resources;
    }

    // Returns available resources indexed by their database IDs.
    public HashMap<Integer, Resource> findAvailableById() throws SQLException {
        HashMap<Integer, Resource> resourcesById = new HashMap<>();
        for (Resource resource : findAvailable()) {
            resourcesById.put(resource.getResourceId(), resource);
        }
        return resourcesById;
    }

    // Finds a resource by ID or returns null when no resource matches.
    public Resource findById(int resourceId) throws SQLException {
        return getResourceById(resourceId);
    }

    // Converts a database row into the matching resource subclass.
    private Resource mapResource(ResultSet result) throws SQLException {
        int id = result.getInt("resource_id");
        String name = result.getString("name");
        String type = result.getString("type");
        int capacity = result.getInt("capacity");
        double hourlyRate = result.getBigDecimal("hourly_rate").doubleValue();
        String status = result.getString("status");
        String normalizedType = type.trim().toUpperCase(Locale.ROOT).replace(' ', '_');

        switch (normalizedType) {
            case "DESK":
                return new Desk(id, name, capacity, hourlyRate, status);
            case "MEETING_ROOM":
                return new MeetingRoom(id, name, capacity, hourlyRate, status);
            case "CONFERENCE_HALL":
                return new ConferenceHall(id, name, capacity, hourlyRate, status);
            default:
                return new GeneralResource(id, name, capacity, hourlyRate, status);
        }
    }
}
