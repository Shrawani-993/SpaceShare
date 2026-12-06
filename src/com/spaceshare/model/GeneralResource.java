package com.spaceshare.model;

public class GeneralResource extends Resource {
    // Creates a resource whose type has no dedicated subclass.
    public GeneralResource(int id, String name, int capacity,
            double hourlyRate, String status) {
        super(id, name, capacity, hourlyRate, status);
    }

    // Calculates the cost as hourly rate times hours.
    @Override
    public double calculateCost(int hours) {
        return getHourlyRate() * hours;
    }
}
