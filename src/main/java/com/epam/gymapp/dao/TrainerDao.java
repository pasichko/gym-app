package com.epam.gymapp.dao;

import com.epam.gymapp.entity.Trainer;

import java.util.List;
import java.util.Optional;

public interface TrainerDao {
    Trainer save(Trainer trainer);
    Trainer update(Long id, Trainer trainer);
    void delete(Long id);
    List<Trainer> findAll();
    Optional<Trainer> findById(Long id);
}
