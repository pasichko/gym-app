package com.epam.gymapp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TrainingDto {
    @DateTimeFormat(pattern = "MM.dd.yyyy")
    private LocalDate fromDate;
    @DateTimeFormat(pattern = "MM.dd.yyyy")
    private LocalDate toDate;
    private String trainerName;
    private String traineeName;
    private String trainingTypeName;
}