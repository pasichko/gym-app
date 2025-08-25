package com.epam.gymapp.dto.rest;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TraineeTrainingResponseDto {
    private String trainingName;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "MM.dd.yyyy")
    private LocalDate trainingDate;
    private String trainingType;
    private Integer trainingDuration;
    private String trainerName;
}
