package com.epam.gymapp.dto.rest;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TrainerTrainingResponseDto{
    private String trainingName;
    private String trainingDate;
    private String trainingType;
    private Integer trainingDuration;
    private String traineeName;
}
