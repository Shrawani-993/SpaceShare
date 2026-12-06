package com.spaceshare.dao;

import com.spaceshare.model.ConferenceHallResource;
import com.spaceshare.model.DeskResource;
import com.spaceshare.model.GeneralResource;
import com.spaceshare.model.MeetingRoomResource;
import com.spaceshare.model.Resource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;

public class ResourceDAO {
    // Returns resources whose database status is AVAILABLE.
    public ArrayList<Resource> findAvailable() throws SQLException {
        ArrayList<Resource> resources = new ArrayList<>();
        String sql = "SELECT resource_id, name, type, capacity, hourly_rate, status "
                + "FROM resources WHERE status = ? ORDER BY resource_id";
        try (Connection connection = DatabaseConnection.getConnection();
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
        String sql = "SELECT resource_id, name, type, capacity, hourly_rate, status "
                + "FROM resources WHERE resource_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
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

    // Converts a database row into the matching resource subclass.
    private Resource mapResource(ResultSet result) throws SQLException {
        int id = result.getInt("resource_id");
        String name = result.getString("name");
        String type = result.getString("type");
        int capacity = result.getInt("capacity");
        java.math.BigDecimal hourlyRate = result.getBigDecimal("hourly_rate");
        String status = result.getString("status");
        String normalizedType = type.trim().toUpperCase(Locale.ROOT).replace(' ', '_');

        switch (normalizedType) {
            case "DESK":
                return new DeskResource(id, name, capacity, hourlyRate, status);
            case "MEETING_ROOM":
                return new MeetingRoomResource(id, name, capacity, hourlyRate, status);
            case "CONFERENCE_HALL":
                return new ConferenceHallResource(id, name, capacity, hourlyRate, status);
            default:
                return new GeneralResource(id, name, type, capacity, hourlyRate, status);
        }
    }
}
