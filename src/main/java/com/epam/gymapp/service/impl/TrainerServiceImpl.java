package com.epam.gymapp.service.impl;

import com.epam.gymapp.entity.Trainee;
import com.epam.gymapp.entity.Trainer;
import com.epam.gymapp.exception.UserNotFoundException;
import com.epam.gymapp.repo.TrainerRepository;
import com.epam.gymapp.service.TrainerService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
public class TrainerServiceImpl implements TrainerService {
    private final Map<String, Integer> usersWithSerialNumbers;
    private final TrainerRepository trainerRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public TrainerServiceImpl(
            TrainerRepository trainerRepository,
            Map<String, Integer> usersWithSerialNumbers
    ) {
        this.trainerRepository = trainerRepository;
        this.usersWithSerialNumbers = usersWithSerialNumbers;
    }

    @Override
    public Trainer create(Trainer trainer) {
        final String username = trainer.getUsername();
        log.info("Attempting to create trainer with username '{}'", username);

        if (usersWithSerialNumbers.containsKey(username)) {
            int serial = usersWithSerialNumbers.get(username) + 1;
            usersWithSerialNumbers.put(username, serial);
            String newUsername = username + serial;
            trainer.setUsername(newUsername);
            log.info("Username '{}' exists. Assigned new username: '{}'", username, newUsername);
        } else {
            usersWithSerialNumbers.put(username, 0);
            log.info("Username '{}' is new. Registered with serial 0.", username);
        }

        Trainer saved = trainerRepository.save(trainer);
        log.info("Trainer created successfully: {}", saved);
        return saved;
    }

    @Override
    public Trainer update(Long id, Trainer trainer) {
        log.info("Updating trainer with ID {} and data: {}", id, trainer);

        Trainer existing = trainerRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Trainer with ID {} not found for update", id);
                    return new EntityNotFoundException("Trainer not found");
                });

        existing.setPassword(trainer.getPassword());
        existing.setActive(trainer.isActive());
        existing.setSpecialization(trainer.getSpecialization());

        log.info("Trainer updated: {}", existing);
        return existing;
    }

    @Override
    public List<Trainer> selectAll() {
        log.info("Fetching all trainers");
        List<Trainer> trainers = trainerRepository.findAll();
        log.info("Fetched {} trainers", trainers.size());
        return trainers;
    }

    @Override
    public Trainer selectById(Long id) {
        log.info("Fetching trainer by ID {}", id);
        return trainerRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Trainer with ID {} not found", id);
                    return new UserNotFoundException(id);
                });
    }

    @Override
    public Trainer selectByUsername(String username) {
        log.info("Fetching trainer by username '{}'", username);
        return trainerRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.warn("Trainer with username '{}' not found", username);
                    return new UserNotFoundException(username);
                });
    }

    @Override
    public Trainer changePasswordByUsername(String username, String password) {
        log.info("Changing password for trainer '{}'", username);
        Trainer trainer = selectByUsername(username);
        trainer.setPassword(password);
        log.info("Password changed for trainer '{}'", username);
        return trainer;
    }

    @Override
    public void deleteByUsername(String username) {
        log.info("Deleting trainer by username '{}'", username);
        trainerRepository.deleteByUsername(username);
        log.info("Trainer with username '{}' deleted", username);
    }

    @Override
    public Trainer changeActiveByUsername(String username) {
        log.info("Toggling active status for trainer '{}'", username);
        Trainer trainer = selectByUsername(username);
        trainer.setActive(!trainer.isActive());
        log.info("Trainer '{}' active status changed to {}", username, trainer.isActive());
        return trainer;
    }

    @Override
    public List<Trainer> getNotAssignedTrainersByTraineeUsername(String username) {
        log.info("Fetching trainers not assigned to trainee '{}'", username);

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Trainer> cq = cb.createQuery(Trainer.class);
        Root<Trainer> trainerRoot = cq.from(Trainer.class);

        Subquery<Long> subquery = cq.subquery(Long.class);
        Root<Trainee> traineeRoot = subquery.from(Trainee.class);
        Join<Trainee, Trainer> traineeTrainerJoin = traineeRoot.join("trainers");

        subquery.select(traineeTrainerJoin.get("id"))
                .where(cb.equal(traineeRoot.get("user").get("username"), username));

        cq.select(trainerRoot)
                .where(cb.not(trainerRoot.get("id").in(subquery)));

        List<Trainer> result = entityManager.createQuery(cq).getResultList();
        log.info("Found {} trainers not assigned to trainee '{}'", result.size(), username);
        return result;
    }
}
