package com.epam.gymapp.dto.rest;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TrainingRequestDto {
    private String traineeUsername;
    private String trainerUsername;
    private String name;
    private String date;
    private Integer duration;
}
