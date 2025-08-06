package com.epam.gymapp.service.impl;

import com.epam.gymapp.dto.rest.RegistrationTrainerRequestDto;
import com.epam.gymapp.dto.rest.TrainerProfileRequestDto;
import com.epam.gymapp.entity.Trainee;
import com.epam.gymapp.entity.Trainer;
import com.epam.gymapp.entity.TrainingType;
import com.epam.gymapp.exception.SpecializationNotFoundException;
import com.epam.gymapp.exception.UserNotFoundException;
import com.epam.gymapp.repo.TraineeRepository;
import com.epam.gymapp.repo.TrainerRepository;
import com.epam.gymapp.repo.TrainingTypeRepository;
import com.epam.gymapp.service.TrainerService;
import com.epam.gymapp.util.Utils;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Slf4j
@RequiredArgsConstructor
@Service
public class TrainerServiceImpl implements TrainerService {
    private final Map<String, Integer> usersWithSerialNumbers;
    private final TrainerRepository trainerRepository;
    private final TraineeRepository traineeRepository;
    private final TrainingTypeRepository trainingTypeRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Trainer create(RegistrationTrainerRequestDto dto) {
        log.info("Creating trainer: {} {}", dto.getFirstName(), dto.getLastName());

        final String baseUsername = Utils.createUsername(dto.getFirstName(), dto.getLastName());
        String username = baseUsername;

        if (usersWithSerialNumbers.containsKey(username)) {
            int serial = usersWithSerialNumbers.get(username) + 1;
            usersWithSerialNumbers.put(username, serial);
            username = baseUsername + serial;
            log.debug("Username collision detected. New username generated: {}", username);
        } else {
            usersWithSerialNumbers.put(username, 0);
            log.debug("Username generated: {}", username);
        }

        Trainer trainer = new Trainer();
        trainer.setUsername(username);
        trainer.setFirstName(dto.getFirstName());
        trainer.setLastName(dto.getLastName());
        trainer.setPassword(Utils.generatePassword());

        if (dto.getSpecId() != null) {
            log.debug("Fetching specialization by ID: {}", dto.getSpecId());
            TrainingType specialization = trainingTypeRepository.findById(dto.getSpecId())
                    .orElseThrow(() -> {
                        log.error("Specialization not found for ID: {}", dto.getSpecId());
                        return new SpecializationNotFoundException(dto.getSpecId());
                    });
            trainer.setSpecialization(specialization);
        }

        Trainer saved = trainerRepository.save(trainer);
        log.info("Trainer saved with username: {}", saved.getUsername());
        return saved;
    }

    @Transactional
    @Override
    public Trainer update(String username, TrainerProfileRequestDto dto) {
        log.info("Updating trainer: {}", username);

        Trainer existing = trainerRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.error("Trainer not found by username: {}", username);
                    return new UserNotFoundException(username);
                });

        if (existing.getFirstName().equals(dto.getFirstName()) &&
                existing.getLastName().equals(dto.getLastName())) {
            log.debug("Username unchanged, updating specialization and status only.");
            existing.setSpecialization(trainingTypeRepository.findById(dto.getSpecId())
                    .orElseThrow(() -> {
                        log.error("Specialization not found: {}", dto.getSpecId());
                        return new SpecializationNotFoundException(dto.getSpecId());
                    }));
            existing.setActive(dto.getIsActive());
            return existing;
        }

        String newUsername = Utils.createUsername(dto.getFirstName(), dto.getLastName());

        if (usersWithSerialNumbers.containsKey(newUsername)) {
            int serial = usersWithSerialNumbers.get(newUsername) + 1;
            usersWithSerialNumbers.put(newUsername, serial);
            newUsername = newUsername + serial;
            log.debug("Username collision during update. New username: {}", newUsername);
        } else {
            usersWithSerialNumbers.put(newUsername, 0);
        }

        existing.setUsername(newUsername);
        existing.setFirstName(dto.getFirstName());
        existing.setLastName(dto.getLastName());
        existing.setSpecialization(trainingTypeRepository.findById(dto.getSpecId())
                .orElseThrow(() -> {
                    log.error("Specialization not found: {}", dto.getSpecId());
                    return new SpecializationNotFoundException(dto.getSpecId());
                }));
        existing.setActive(dto.getIsActive());

        log.info("Trainer updated: oldUsername={}, newUsername={}", username, newUsername);
        return existing;
    }

    @Override
    public List<Trainer> selectAll() {
        log.info("Selecting all trainers");
        return trainerRepository.findAll();
    }

    @Override
    public Trainer selectById(Long id) {
        log.info("Selecting trainer by ID: {}", id);
        return trainerRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Trainer not found by ID: {}", id);
                    return new UserNotFoundException(id);
                });
    }

    @Override
    public Trainer selectByUsername(String username) {
        log.info("Selecting trainer by username: {}", username);
        return trainerRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.error("Trainer not found by username: {}", username);
                    return new UserNotFoundException(username);
                });
    }

    @Transactional
    @Override
    public Trainer changePasswordByUsername(String username, String password) {
        log.info("Changing password for trainer: {}", username);
        Trainer trainer = selectByUsername(username);
        trainer.setPassword(password);
        return trainer;
    }

    @Override
    public void deleteByUsername(String username) {
        log.info("Deleting trainer by username: {}", username);
        trainerRepository.deleteByUsername(username);
    }

    @Transactional
    @Override
    public Trainer changeActiveByUsername(String username) {
        log.info("Toggling active status for trainer: {}", username);
        Trainer trainer = selectByUsername(username);
        trainer.setActive(!trainer.isActive());
        return trainer;
    }

    @Transactional
    @Override
    public List<Trainer> getNotAssignedTrainersByTraineeUsername(String username) {
        log.info("Getting not assigned trainers for trainee: {}", username);

        traineeRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.error("Trainee not found: {}", username);
                    return new UserNotFoundException(username);
                });

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Trainer> cq = cb.createQuery(Trainer.class);
        Root<Trainer> trainerRoot = cq.from(Trainer.class);

        Subquery<Long> subquery = cq.subquery(Long.class);
        Root<Trainee> traineeRoot = subquery.from(Trainee.class);
        Join<Trainee, Trainer> traineeTrainerJoin = traineeRoot.join("trainers");

        subquery.select(traineeTrainerJoin.get("id"))
                .where(cb.equal(traineeRoot.get("username"), username));

        cq.select(trainerRoot)
                .where(cb.not(trainerRoot.get("id").in(subquery)),
                        cb.isTrue(trainerRoot.get("isActive")));

        List<Trainer> result = entityManager.createQuery(cq).getResultList();
        log.info("Found {} trainers not assigned to trainee: {}", result.size(), username);
        return result;
    }
}
