package com.epam.trainerworkload.repo;

import com.epam.trainerworkload.document.TrainerWorkload;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface TrainerWorkloadRepository
        extends MongoRepository<TrainerWorkload, String> {
    Optional<TrainerWorkload> findByTrainerUsername(String trainerUsername);
    List<TrainerWorkload> findByTrainerFirstNameAndTrainerLastName(String firstName, String lastName);
}