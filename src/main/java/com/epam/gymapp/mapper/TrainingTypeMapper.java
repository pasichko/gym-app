package com.epam.gymapp.mapper;

import com.epam.gymapp.dto.rest.TrainingTypeDto;
import com.epam.gymapp.entity.TrainingType;

public class TrainingTypeMapper {
    public static TrainingTypeDto toDto(TrainingType trainingType) {
        return new TrainingTypeDto(trainingType.getName().toString(),
                                   trainingType.getId());
    }
}
