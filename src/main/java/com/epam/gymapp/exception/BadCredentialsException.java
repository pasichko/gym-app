package com.epam.gymapp.exception;

public class BadCredentialsException extends RuntimeException {
    public BadCredentialsException() {
        super("Password is incorrect.");
    }
}
