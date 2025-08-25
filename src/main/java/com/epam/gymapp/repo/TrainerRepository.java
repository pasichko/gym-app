package com.epam.gymapp.repo;

import com.epam.gymapp.entity.Trainer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TrainerRepository extends JpaRepository<Trainer,Long> {
    Optional<Trainer> findByUsername(String username);
    void deleteByUsername(String username);
    List<Trainer> findByUsernameIn(List<String> usernames);
}
