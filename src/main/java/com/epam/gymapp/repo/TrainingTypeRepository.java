package com.epam.gymapp.repo;

import com.epam.gymapp.entity.TrainingType;
import com.epam.gymapp.entity.Type;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TrainingTypeRepository extends JpaRepository<TrainingType, Long> {
    Optional<TrainingType> findByName(Type name);
}
