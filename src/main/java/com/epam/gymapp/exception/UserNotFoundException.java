package com.epam.gymapp.exception;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String username) {
        super("User " + username + " not found!");
    }

    public UserNotFoundException(Long id) {
        super("User with " + id + " id not found!");
    }
}
