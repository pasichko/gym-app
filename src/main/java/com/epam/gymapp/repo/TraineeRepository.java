package com.epam.gymapp.repo;

import com.epam.gymapp.entity.Trainee;
import com.epam.gymapp.entity.Trainer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.Set;

@Repository
public interface TraineeRepository extends JpaRepository<Trainee, Long> {
    Optional<Trainee> findByUsername(String username);
    void deleteByUsername(String username);
    Optional<Trainee> findByUsernameAndPassword(String username, String password);
    Set<Trainer> findAllByUsername(String username);
}
