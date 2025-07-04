package com.epam.gymapp.dao;

import com.epam.gymapp.entity.Trainee;

import java.util.List;
import java.util.Optional;

public interface TraineeDao {
    Trainee save(Trainee trainee);
    Trainee update(Long id, Trainee trainee);
    void delete(Long id);
    List<Trainee> findAll();
    Optional<Trainee> findById(Long id);
}
