package com.epam.gymapp.service.impl;

import com.epam.gymapp.dao.impl.TrainingDaoImpl;
import com.epam.gymapp.entity.Training;
import com.epam.gymapp.service.TrainingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class TrainingServiceImpl implements TrainingService {
    @Autowired
    private TrainingDaoImpl trainingDaoImpl;

    @Override
    public Training create(Training training) {
        log.info("Creating training: {}", training);
        Training saved = trainingDaoImpl.save(training);
        log.info("Training created: {}", saved);
        return saved;
    }

    @Override
    public List<Training> selectAll() {
        log.info("Fetching all trainings");
        List<Training> trainings = trainingDaoImpl.findAll();
        log.info("Found {} trainings", trainings.size());
        return trainings;
    }
}
