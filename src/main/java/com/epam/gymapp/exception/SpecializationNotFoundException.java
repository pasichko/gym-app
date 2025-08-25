package com.epam.gymapp.exception;

public class SpecializationNotFoundException extends RuntimeException {
    public SpecializationNotFoundException(Long specId) {
        super("Specialization with id=" + specId + " not found");
    }
}
