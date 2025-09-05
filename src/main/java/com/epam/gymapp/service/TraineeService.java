package com.epam.gymapp.service;

import com.epam.gymapp.dto.rest.RegistrationResponseDto;
import com.epam.gymapp.dto.rest.RegistrationTraineeRequestDto;
import com.epam.gymapp.dto.rest.TraineeProfileRequestDto;
import com.epam.gymapp.entity.Trainee;
import com.epam.gymapp.entity.Trainer;

import java.util.List;

public interface TraineeService {
    RegistrationResponseDto create(RegistrationTraineeRequestDto dto);
    Trainee update(String username, TraineeProfileRequestDto dto);
    void deleteByUsername(String username);
    Trainee selectByUsername(String username);
    Trainee changePasswordByUsername(String username, String password);
    Trainee changeActiveByUsername(String username, Boolean isActive);
    List<Trainer> updateTraineeTrainers(String traineeUsername, List<String> newTrainerUsernames);
}
