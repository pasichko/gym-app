package com.epam.gymapp.dto;

import lombok.Getter;

import java.time.LocalDate;

@Getter
public class TrainingDto {
    private LocalDate fromDate;
    private LocalDate toDate;
    private String trainerName;
    private String traineeName;
    private String trainingTypeName;
}
