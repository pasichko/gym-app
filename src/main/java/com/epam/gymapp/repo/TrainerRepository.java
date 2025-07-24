package com.epam.gymapp.repo;

import com.epam.gymapp.entity.Trainee;
import com.epam.gymapp.entity.Trainer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TrainerRepository extends JpaRepository<Trainer,Long> {
    Optional<Trainer> findByUsername(String username);
    void deleteByUsername(String username);
    Optional<Trainer> findByUsernameAndPassword(String username, String password);
}
