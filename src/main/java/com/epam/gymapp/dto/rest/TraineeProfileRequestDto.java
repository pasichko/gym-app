package com.epam.gymapp.dto.rest;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TraineeProfileRequestDto {
    private String firstName;
    private String lastName;
    private String dateOfBirth;
    private String address;
    private Boolean isActive;
}
