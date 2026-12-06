package com.spaceshare.exception;

public class InvalidBookingException extends Exception {
    private static final long serialVersionUID = 1L;

    // Explains why the requested booking details are invalid.
    public InvalidBookingException(String message) {
        super(message);
    }
}
