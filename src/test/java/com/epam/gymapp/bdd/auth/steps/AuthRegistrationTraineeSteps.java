package com.epam.gymapp.bdd.auth.steps;

import com.epam.gymapp.dto.rest.RegistrationResponseDto;
import com.epam.gymapp.service.impl.TraineeServiceImpl;
import io.cucumber.java.en.Given;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class AuthRegistrationTraineeSteps {
    private final TraineeServiceImpl traineeService;

    public AuthRegistrationTraineeSteps(TraineeServiceImpl traineeService) {
        this.traineeService = traineeService;
    }

    private RegistrationResponseDto mockResponse(String username, String password) {
        RegistrationResponseDto response = new RegistrationResponseDto();
        response.setUsername(username);
        response.setPassword(password);
        return response;
    }

    @Given("a trainee registration request with firstName {string}, lastName {string}, dateOfBirth {string} and address {string}")
    public void givenTraineeRegistrationRequest(String firstName, String lastName, String dateOfBirth, String address) {
        if (firstName != null && !firstName.trim().isEmpty()) {
            when(traineeService.create(any()))
                    .thenReturn(mockResponse(
                            firstName.toLowerCase() + "." + lastName.toLowerCase(),
                            "generatedPassword123"));
        } else {
            when(traineeService.create(any()))
                    .thenThrow(new RuntimeException("Missing firstName"));
        }
    }

}