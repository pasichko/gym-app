package com.epam.gymapp.dto.rest;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TrainerProfileRequestDto {
    private String firstName;
    private String lastName;
    private Long specId;
    private Boolean isActive;
}
