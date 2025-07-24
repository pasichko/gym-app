package com.epam.gymapp.service;

import com.epam.gymapp.entity.Trainee;

import java.util.List;
import java.util.Optional;

public interface TraineeService {
    Trainee create(Trainee trainee);
    Trainee update(Long id, Trainee trainee);
    void deleteById(Long id);
    void deleteByUsername(String username);
    List<Trainee> selectAll();
    Trainee selectById(Long id);
    Trainee selectByUsername(String username);
    Trainee changePasswordByUsername(String username, String password);
    Trainee changeActiveByUsername(String username);
    void updateTraineeTrainers(String traineeUsername, List<Long> newTrainerIds);
}
