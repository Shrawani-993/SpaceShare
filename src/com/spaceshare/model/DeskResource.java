package com.spaceshare.model;

import java.math.BigDecimal;

public class DeskResource extends Resource {
    // Creates a desk using its database details.
    public DeskResource(int resourceId, String name, int capacity,
            BigDecimal hourlyRate, String status) {
        super(resourceId, name, "DESK", capacity, hourlyRate, status);
    }

    // Calculates the desk price for the requested hours.
    @Override
    public BigDecimal calculateCost(int durationHours) {
        return standardCost(durationHours);
    }
}
