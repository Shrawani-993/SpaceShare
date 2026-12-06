package com.spaceshare.model;

public class User {
    private final int userId;
    private final String name;
    private final String email;
    private final String membership;

    // Stores the details for one registered user.
    public User(int userId, String name, String email, String membership) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.membership = membership;
    }

    // Returns this user's database ID.
    public int getUserId() {
        return userId;
    }

    // Returns this user's name.
    public String getName() {
        return name;
    }

    // Returns this user's email address.
    public String getEmail() {
        return email;
    }

    // Returns this user's membership level.
    public String getMembership() {
        return membership;
    }

    // Returns a readable summary of the user.
    @Override
    public String toString() {
        return userId + " | " + name + " | " + email + " | " + membership;
    }
}
