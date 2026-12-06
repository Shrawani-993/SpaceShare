package com.spaceshare.model;

public class User {
    private int id;
    private String name;
    private String email;
    private String membership;

    // Stores the details for one registered user.
    public User(int id, String name, String email, String membership) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.membership = membership;
    }

    // Returns this user's ID.
    public int getId() {
        return id;
    }

    // Returns this user's database ID.
    public int getUserId() {
        return id;
    }

    // Updates this user's ID.
    public void setId(int id) {
        this.id = id;
    }

    // Returns this user's name.
    public String getName() {
        return name;
    }

    // Updates this user's name.
    public void setName(String name) {
        this.name = name;
    }

    // Returns this user's email address.
    public String getEmail() {
        return email;
    }

    // Updates this user's email address.
    public void setEmail(String email) {
        this.email = email;
    }

    // Returns this user's membership level.
    public String getMembership() {
        return membership;
    }

    // Updates this user's membership level.
    public void setMembership(String membership) {
        this.membership = membership;
    }

    // Returns the membership discount as a decimal fraction.
    public double getDiscount() {
        return "PREMIUM".equalsIgnoreCase(membership) ? 0.15 : 0.0;
    }

    // Returns a readable summary of the user.
    @Override
    public String toString() {
        return id + " | " + name + " | " + email + " | " + membership;
    }
}
