package com.epam.gymapp.service;

import com.epam.gymapp.entity.TrainingType;
import com.epam.gymapp.entity.Type;

public interface TrainingTypeService {
    TrainingType selectByName(Type name);
}
