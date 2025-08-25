package com.epam.gymapp.exception;

public class BadCredentialsException extends RuntimeException {
    public BadCredentialsException() {
        super("Login or password is incorrect.");
    }
}
