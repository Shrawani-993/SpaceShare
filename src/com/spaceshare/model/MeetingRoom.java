package com.spaceshare.model;

public class MeetingRoom extends Resource {
    // Creates a meeting room with its stored resource details.
    public MeetingRoom(int id, String name, int capacity,
            double hourlyRate, String status) {
        super(id, name, capacity, hourlyRate, status);
    }

    // Calculates the hourly cost with a five percent cleaning charge.
    @Override
    public double calculateCost(int hours) {
        return getHourlyRate() * hours * 1.05;
    }

    // Returns this resource's type for display.
    @Override
    public String getType() {
        return "MEETING_ROOM";
    }
}
