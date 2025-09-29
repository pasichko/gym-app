package com.epam.gymapp.service;

import com.epam.gymapp.dto.TrainingDto;
import com.epam.gymapp.dto.rest.TraineeTrainingRequestDto;
import com.epam.gymapp.dto.rest.TrainingRequestDto;
import com.epam.gymapp.entity.Training;

import java.util.List;

public interface TrainingService {
    Training create(TrainingRequestDto dto);
    List<Training> selectAll();
    List<Training> getTraineeTrainingListByUsernameAndCriteria(String username, TrainingDto filter);
    List<Training> getTrainerTrainingListByUsernameAndCriteria(String username, TrainingDto filter);
    void deleteTrainingById(Long id);
    Training getTrainingById(Long id);
}
