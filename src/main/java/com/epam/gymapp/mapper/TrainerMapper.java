package com.epam.gymapp.mapper;

import com.epam.gymapp.dto.rest.*;
import com.epam.gymapp.entity.Trainer;

import java.util.List;

public class TrainerMapper {
    public static TrainerProfileResponseDto toDto(Trainer trainer) {
        List<TrainerTraineesDto> trainersList = trainer.getTrainees().stream()
                .map(trainee -> new TrainerTraineesDto(
                        trainee.getUsername(),
                        trainee.getFirstName(),
                        trainee.getLastName()
                ))
                .toList();

        return new TrainerProfileResponseDto(
                trainer.getFirstName(),
                trainer.getLastName(),
                trainer.getSpecialization().getId(),
                trainer.isActive(),
                trainersList);
    }

    public static List<NotAssignedTrainerDto> toNotAssignedDto(List<Trainer> trainers) {
        return trainers
                .stream()
                .map(trainer -> new NotAssignedTrainerDto(
                        trainer.getUsername(),
                        trainer.getFirstName(),
                        trainer.getLastName(),
                        trainer.getSpecialization().getId()
                ))
                .toList();
    }

    public static RegistrationResponseDto toResponseDto(Trainer trainer) {
        return new RegistrationResponseDto(
                trainer.getUsername(),
                trainer.getPassword()
        );
    }

    public static TraineeTrainersResponseDto toTraineeTrainersDto(Trainer trainer) {
        return new TraineeTrainersResponseDto(
                trainer.getUsername(),
                trainer.getFirstName(),
                trainer.getLastName(),
                trainer.getSpecialization().getId()
        );
    }
}
