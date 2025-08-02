package com.epam.gymapp.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class TrainingDto {
    private LocalDate fromDate;
    private LocalDate toDate;
    private String trainerName;
    private String traineeName;
    private String trainingTypeName;
}
