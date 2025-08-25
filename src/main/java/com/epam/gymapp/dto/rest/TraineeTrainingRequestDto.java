package com.epam.gymapp.dto.rest;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TraineeTrainingRequestDto {
    private LocalDate fromDate;
    private LocalDate toDate;
    private String trainerName;
    private String trainingTypeName;
}
