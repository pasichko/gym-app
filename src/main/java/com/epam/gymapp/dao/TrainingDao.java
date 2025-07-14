package com.epam.gymapp.dao;

import com.epam.gymapp.entity.Training;

import java.util.List;

public interface TrainingDao {
    Training save(Training training);
    List<Training> findAll();
}
