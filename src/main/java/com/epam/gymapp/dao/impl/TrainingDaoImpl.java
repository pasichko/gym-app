package com.epam.gymapp.dao.impl;

import com.epam.gymapp.dao.TrainingDao;
import com.epam.gymapp.entity.Training;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Repository
public class TrainingDaoImpl implements TrainingDao {
    private Map<Long, Training> storage;
    private Long trainingId = 1L;

    @Override
    public Training save(Training training) {
        Training previous = storage.put(trainingId++, training);
        log.info("Saved Training '{}' with generated ID {}", training.getName(), trainingId - 1);
        return previous;
    }

    @Override
    public List<Training> findAll() {
        log.debug("Retrieving all Trainings. Total count: {}", storage.size());
        return new ArrayList<>(storage.values());
    }

    @Autowired
    public void setTrainingStorage(Map<Long, Training> storage) {
        this.storage = storage;
        log.debug("Training storage injected. Current size: {}", storage.size());
    }
}
