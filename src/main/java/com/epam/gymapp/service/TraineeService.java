package com.epam.gymapp.service;

import com.epam.gymapp.dto.rest.RegistrationTraineeRequestDto;
import com.epam.gymapp.dto.rest.TraineeProfileRequestDto;
import com.epam.gymapp.entity.Trainee;
import com.epam.gymapp.entity.Trainer;

import java.util.List;

public interface TraineeService {
    Trainee create(RegistrationTraineeRequestDto dto);
    Trainee update(String username, TraineeProfileRequestDto dto);
    void deleteById(Long id);
    void deleteByUsername(String username);
    List<Trainee> selectAll();
    Trainee selectById(Long id);
    Trainee selectByIdAndTrainers(Long id);
    Trainee selectByUsername(String username);
    Trainee changePasswordByUsername(String username, String password);
    Trainee changeActiveByUsername(String username, Boolean isActive);
    List<Trainer> updateTraineeTrainers(String traineeUsername, List<String> newTrainerUsernames);
}
