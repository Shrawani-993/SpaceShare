package com.spaceshare.exception;

public class SpaceShareException extends Exception {
    private static final long serialVersionUID = 1L;

    // Creates a checked application error with a helpful message.
    public SpaceShareException(String message) {
        super(message);
    }
}
