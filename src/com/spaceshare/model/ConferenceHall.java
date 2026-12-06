package com.spaceshare.model;

public class ConferenceHall extends Resource {
    // Creates a conference hall with its stored resource details.
    public ConferenceHall(int id, String name, int capacity,
            double hourlyRate, String status) {
        super(id, name, capacity, hourlyRate, status);
    }

    // Calculates the hourly cost and adds the fixed setup fee.
    @Override
    public double calculateCost(int hours) {
        return getHourlyRate() * hours + 500;
    }

    // Returns this resource's type for display.
    @Override
    public String getType() {
        return "CONFERENCE_HALL";
    }
}
