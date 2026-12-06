package com.spaceshare.model;

import java.math.BigDecimal;

public abstract class Resource implements Billable {
    private final int resourceId;
    private final String name;
    private final String type;
    private final int capacity;
    private final BigDecimal hourlyRate;
    private final String status;

    // Stores the resource details read from the database.
    protected Resource(int resourceId, String name, String type, int capacity,
            BigDecimal hourlyRate, String status) {
        this.resourceId = resourceId;
        this.name = name;
        this.type = type;
        this.capacity = capacity;
        this.hourlyRate = hourlyRate;
        this.status = status;
    }

    // Returns this resource's database ID.
    public int getResourceId() {
        return resourceId;
    }

    // Returns this resource's display name.
    public String getName() {
        return name;
    }

    // Returns this resource's type.
    public String getType() {
        return type;
    }

    // Returns the number of people this resource can hold.
    public int getCapacity() {
        return capacity;
    }

    // Returns this resource's hourly price.
    public BigDecimal getHourlyRate() {
        return hourlyRate;
    }

    // Returns this resource's current status.
    public String getStatus() {
        return status;
    }

    // Multiplies the hourly price by the requested duration.
    protected BigDecimal standardCost(int durationHours) {
        return hourlyRate.multiply(BigDecimal.valueOf(durationHours));
    }

    // Returns a readable summary of the resource.
    @Override
    public String toString() {
        return resourceId + " | " + name + " | " + type + " | capacity "
                + capacity + " | $" + hourlyRate + "/hour | " + status;
    }
}
