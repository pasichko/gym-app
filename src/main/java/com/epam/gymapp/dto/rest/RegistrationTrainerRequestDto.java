package com.epam.gymapp.dto.rest;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RegistrationTrainerRequestDto {
    private String firstName;
    private String lastName;
    private Long specId;
}
