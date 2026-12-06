package com.spaceshare.model;

public class Desk extends Resource {
    // Creates a desk with its stored resource details.
    public Desk(int id, String name, int capacity, double hourlyRate, String status) {
        super(id, name, capacity, hourlyRate, status);
    }

    // Calculates the desk cost as hourly rate times hours.
    @Override
    public double calculateCost(int hours) {
        return getHourlyRate() * hours;
    }

    // Returns this resource's type for display.
    @Override
    public String getType() {
        return "DESK";
    }
}
