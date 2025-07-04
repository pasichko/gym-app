package com.epam.gymapp.service;

import com.epam.gymapp.entity.Trainee;

import java.util.List;
import java.util.Optional;

public interface TraineeService {
    Trainee create(Trainee trainee);
    Trainee update(Long id, Trainee trainee);
    void delete(Long id);
    List<Trainee> selectAll();
    Optional<Trainee> selectById(Long id);
}
