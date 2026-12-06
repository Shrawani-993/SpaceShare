package com.spaceshare.exception;

public class UserNotFoundException extends SpaceShareException {
    private static final long serialVersionUID = 1L;

    // Explains that the selected user ID does not exist.
    public UserNotFoundException(String message) {
        super(message);
    }
}
