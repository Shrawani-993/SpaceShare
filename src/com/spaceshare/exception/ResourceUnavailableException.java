package com.spaceshare.exception;

public class ResourceUnavailableException extends Exception {
    private static final long serialVersionUID = 1L;

    // Explains why the selected resource cannot be booked.
    public ResourceUnavailableException(String message) {
        super(message);
    }
}
