package com.epam.gymapp.dto.rest;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RegistrationTraineeRequestDto {
    private String firstName;
    private String lastName;
    private String dateOfBirth;
    private String address;
}
