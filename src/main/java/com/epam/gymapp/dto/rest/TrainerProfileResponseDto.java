package com.epam.gymapp.dto.rest;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TrainerProfileResponseDto {
    private String firstName;
    private String lastName;
    private Long specId;
    private Boolean isActive;
    private List<TrainerTraineesDto> trainersList;
}
