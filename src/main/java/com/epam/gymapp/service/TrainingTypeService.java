package com.epam.gymapp.service;

import com.epam.gymapp.entity.TrainingType;
import com.epam.gymapp.entity.Type;

import java.util.List;

public interface TrainingTypeService {
    TrainingType selectByName(Type name);
    List<TrainingType> selectAllTrainingTypes();
}
