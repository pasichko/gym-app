package com.epam.gymapp.dto;

import com.epam.gymapp.entity.Action;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

@Data
@AllArgsConstructor
public class WorkloadRequest {
    private String trainerUsername;
    private String trainerFirstName;
    private String trainerLastName;
    private boolean isActive;
    private LocalDate trainingDate;
    private int trainingDuration;
    private Action actionType;

    public boolean getIsActive() {
        return isActive;
    }
}