package com.epam.gymapp.mapper;

import com.epam.gymapp.dto.rest.RegistrationResponseDto;
import com.epam.gymapp.dto.rest.TraineeProfileRequestDto;
import com.epam.gymapp.dto.rest.TraineeProfileResponseDto;
import com.epam.gymapp.dto.rest.TraineeTrainersDto;
import com.epam.gymapp.entity.Trainee;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class TraineeMapper {
    public static DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");

    public static TraineeProfileResponseDto toDto(Trainee trainee) {
        List<TraineeTrainersDto> trainersList = trainee.getTrainers().stream()
                .map(trainer -> new TraineeTrainersDto(
                        trainer.getUsername(),
                        trainer.getSpecialization() != null ? trainer.getSpecialization().getId() : null
                ))
                .toList();

        return new TraineeProfileResponseDto(
                trainee.getUsername(),
                trainee.getFirstName(),
                trainee.getLastName(),
                trainee.getDateOfBirth(),
                trainee.getAddress(),
                trainee.isActive(),
                trainersList);
    }

    public static RegistrationResponseDto toResponseDto(Trainee trainee) {
        return new RegistrationResponseDto(
                trainee.getUsername(),
                trainee.getPassword()
        );
    }
}
