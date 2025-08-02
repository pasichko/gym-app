package com.epam.gymapp.service;

import com.epam.gymapp.entity.Trainer;

import java.util.List;

public interface TrainerService {
    Trainer create(Trainer trainer);
    Trainer update(Trainer trainer);
    List<Trainer> selectAll();
    Trainer selectById(Long id);
    Trainer selectByUsername(String username);
    Trainer changePasswordByUsername(String username, String password);
    void deleteByUsername(String username);
    Trainer changeActiveByUsername(String username);
    List<Trainer> getNotAssignedTrainersByTraineeUsername(String username);
}
