package com.epam.gymapp.bdd.steps;

import com.epam.gymapp.dto.rest.RegistrationResponseDto;
import com.epam.gymapp.dto.rest.RegistrationTraineeRequestDto;
import com.epam.gymapp.service.impl.TraineeServiceImpl;
import io.cucumber.java.en.Given;
import lombok.RequiredArgsConstructor;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.when;

@RequiredArgsConstructor
public class AuthRegistrationTraineeSteps {
    private final TraineeServiceImpl traineeService;

    private RegistrationResponseDto mockResponse(String username, String password) {
        RegistrationResponseDto response = new RegistrationResponseDto();
        response.setUsername(username);
        response.setPassword(password);
        return response;
    }

    @Given("the trainee registration service is set up for a successful registration")
    public void setupServiceForSuccess() {
        when(traineeService.create(argThat(dto ->
                dto.getFirstName() != null && !dto.getFirstName().isBlank()
        ))).thenAnswer(invocation -> {
            RegistrationTraineeRequestDto dto = invocation.getArgument(0);
            String username = dto.getFirstName().toLowerCase() + "." + dto.getLastName().toLowerCase();
            return mockResponse(username, "generatedPassword123");
        });
    }

    @Given("the trainee registration service is set up to fail for a missing first name")
    public void setupServiceForFirstNameFailure() {
        when(traineeService.create(argThat(dto ->
                dto.getFirstName() == null || dto.getFirstName().isBlank()
        ))).thenThrow(new IllegalArgumentException("First name is required"));
    }
}