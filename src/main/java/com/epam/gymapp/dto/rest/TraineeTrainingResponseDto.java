package com.epam.gymapp.dto.rest;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.PrimitiveIterator;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TraineeTrainingResponseDto {
    private String trainingName;
    private String trainingDate;
    private String trainingType;
    private Integer trainingDuration;
    private String trainerName;
}
