package com.epam.gymapp.service;

import com.epam.gymapp.entity.Trainee;
import com.epam.gymapp.entity.Trainer;

import java.util.List;
import java.util.Optional;

public interface TrainerService {
    Trainer create(Trainer trainer);
    Trainer update(Long id, Trainer trainer);
    List<Trainer> selectAll();
    Optional<Trainer> selectById(Long id);
}
