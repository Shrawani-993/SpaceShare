package com.spaceshare.model;

public abstract class Resource {
    private int id;
    private String name;
    private int capacity;
    private double hourlyRate;
    private String status;

    // Stores the common details for a shared workspace resource.
    public Resource(int id, String name, int capacity, double hourlyRate, String status) {
        this.id = id;
        this.name = name;
        this.capacity = capacity;
        this.hourlyRate = hourlyRate;
        this.status = status;
    }

    // Returns this resource's ID.
    public int getId() {
        return id;
    }

    // Returns this resource's database ID.
    public int getResourceId() {
        return id;
    }

    // Updates this resource's ID.
    public void setId(int id) {
        this.id = id;
    }

    // Returns this resource's display name.
    public String getName() {
        return name;
    }

    // Updates this resource's display name.
    public void setName(String name) {
        this.name = name;
    }

    // Returns the number of people this resource can hold.
    public int getCapacity() {
        return capacity;
    }

    // Updates the number of people this resource can hold.
    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    // Returns this resource's hourly price.
    public double getHourlyRate() {
        return hourlyRate;
    }

    // Updates this resource's hourly price.
    public void setHourlyRate(double hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    // Returns this resource's current status.
    public String getStatus() {
        return status;
    }

    // Updates this resource's current status.
    public void setStatus(String status) {
        this.status = status;
    }

    // Calculates this resource's cost for the requested number of hours.
    public abstract double calculateCost(int hours);

    // Calculates the cost and applies a 10 percent discount for SAVE10.
    public double calculateCost(int hours, String promoCode) {
        double cost = calculateCost(hours);
        if ("SAVE10".equals(promoCode)) {
            return cost * 0.90;
        }
        return cost;
    }

    // Prints the resource's details.
    public void displayInfo() {
        System.out.println(toString());
    }

    // Returns the resource type for display.
    public String getType() {
        return "RESOURCE";
    }

    // Returns a readable summary for menus and other displays.
    @Override
    public String toString() {
        return id + " | " + name + " | " + getType() + " | capacity "
                + capacity + " | $" + hourlyRate + "/hour | " + status;
    }
}
