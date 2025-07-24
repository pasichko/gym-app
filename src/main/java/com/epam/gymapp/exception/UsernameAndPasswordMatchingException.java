package com.epam.gymapp.exception;

public class UsernameAndPasswordMatchingException extends RuntimeException {
    public UsernameAndPasswordMatchingException(String message) {
        super(message);
    }
}
