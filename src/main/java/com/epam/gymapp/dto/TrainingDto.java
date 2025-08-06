package com.epam.gymapp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TrainingDto {
    private LocalDate fromDate;
    private LocalDate toDate;
    private String trainerName;
    private String traineeName;
    private String trainingTypeName;
}
