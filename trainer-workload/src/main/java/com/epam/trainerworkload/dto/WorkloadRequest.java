package com.epam.trainerworkload.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

import java.time.LocalDate;

@Data
public class WorkloadRequest {
    @NotBlank
    private String trainerUsername;
    @NotBlank
    private String trainerFirstName;
    @NotBlank
    private String trainerLastName;
    @NotNull
    private boolean isActive;
    @NotNull
    private LocalDate trainingDate;
    @PositiveOrZero
    @NotNull
    private Long trainingDuration;
    @NotBlank
    private String actionType;

    public boolean getIsActive() {
        return isActive;
    }
}