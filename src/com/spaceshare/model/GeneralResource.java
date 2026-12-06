package com.spaceshare.model;

import java.math.BigDecimal;

public class GeneralResource extends Resource {
    // Creates a resource for a type not represented by a specific subclass.
    public GeneralResource(int resourceId, String name, String type, int capacity,
            BigDecimal hourlyRate, String status) {
        super(resourceId, name, type, capacity, hourlyRate, status);
    }

    // Calculates the resource price for the requested hours.
    @Override
    public BigDecimal calculateCost(int durationHours) {
        return standardCost(durationHours);
    }
}
