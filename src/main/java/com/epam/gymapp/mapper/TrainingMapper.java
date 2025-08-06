package com.epam.gymapp.mapper;

import com.epam.gymapp.dto.rest.TraineeTrainingResponseDto;
import com.epam.gymapp.dto.rest.TrainerTrainingResponseDto;
import com.epam.gymapp.entity.Training;

import java.util.List;

public class TrainingMapper {
    public static List<TraineeTrainingResponseDto> toTraineeDto(List<Training> trainings) {
        return trainings.stream()
                .map(training -> new TraineeTrainingResponseDto(
                    training.getName(),
                    training.getDate().toString(),
                    training.getTrainingType().getName().toString(),
                    training.getDuration(),
         training.getTrainer().getFirstName() +
                    " " + training.getTrainer().getLastName()
                ))
                .toList();
    }

    public static List<TrainerTrainingResponseDto> toTrainerDto(List<Training> trainings) {
        return trainings.stream()
                .map(training -> new TrainerTrainingResponseDto(
                        training.getName(),
                        training.getDate().toString(),
                        training.getTrainingType().getName().toString(),
                        training.getDuration(),
                        training.getTrainee().getFirstName() +
                                " " + training.getTrainee().getLastName()
                ))
                .toList();
    }
}
