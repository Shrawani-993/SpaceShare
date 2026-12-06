package com.spaceshare.model;

import java.math.BigDecimal;

public class ConferenceHallResource extends Resource {
    // Creates a conference hall using its database details.
    public ConferenceHallResource(int resourceId, String name, int capacity,
            BigDecimal hourlyRate, String status) {
        super(resourceId, name, "CONFERENCE_HALL", capacity, hourlyRate, status);
    }

    // Calculates the conference hall price for the requested hours.
    @Override
    public BigDecimal calculateCost(int durationHours) {
        return standardCost(durationHours);
    }
}
