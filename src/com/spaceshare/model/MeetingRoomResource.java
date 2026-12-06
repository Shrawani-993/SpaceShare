package com.spaceshare.model;

import java.math.BigDecimal;

public class MeetingRoomResource extends Resource {
    // Creates a meeting room using its database details.
    public MeetingRoomResource(int resourceId, String name, int capacity,
            BigDecimal hourlyRate, String status) {
        super(resourceId, name, "MEETING_ROOM", capacity, hourlyRate, status);
    }

    // Calculates the meeting room price for the requested hours.
    @Override
    public BigDecimal calculateCost(int durationHours) {
        return standardCost(durationHours);
    }
}
