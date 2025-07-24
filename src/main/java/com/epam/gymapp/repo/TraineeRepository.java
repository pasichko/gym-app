package com.epam.gymapp.repo;

import com.epam.gymapp.entity.Trainee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TraineeRepository extends JpaRepository<Trainee, Long> {
    Optional<Trainee> findByUsername(String username);
    void deleteByUsername(String username);
    Optional<Trainee> findByIdAndUsernameAndPassword(Long id, String username, String password);
}
