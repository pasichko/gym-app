package com.epam.gymapp.service.impl;

import com.epam.gymapp.entity.Trainee;
import com.epam.gymapp.entity.Trainer;
import com.epam.gymapp.exception.UserNotFoundException;
import com.epam.gymapp.repo.TraineeRepository;
import com.epam.gymapp.repo.TrainerRepository;
import com.epam.gymapp.service.TraineeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@RequiredArgsConstructor
@Service
public class TraineeServiceImpl implements TraineeService {
    private final Map<String, Integer> usersWithSerialNumbers;
    private final TraineeRepository traineeRepository;
    private final TrainerRepository trainerRepository;

    @Override
    public Trainee create(Trainee trainee) {
        final String username = trainee.getUsername();
        log.info("Attempting to create trainee with username '{}'", username);

        if (usersWithSerialNumbers.containsKey(username)) {
            int serial = usersWithSerialNumbers.get(username) + 1;
            usersWithSerialNumbers.put(username, serial);
            String newUsername = username + serial;
            trainee.setUsername(newUsername);
            log.info("Username '{}' already exists. Assigned new username: '{}'", username, newUsername);
        } else {
            usersWithSerialNumbers.put(username, 0);
            log.info("Username '{}' is new. Registered with serial 0.", username);
        }

        Trainee saved = traineeRepository.save(trainee);
        log.info("Trainee created successfully: {}", saved);
        return saved;
    }

    @Transactional
    @Override
    public Trainee update(Trainee trainee) {
        log.info("Updating trainee with username '{}'", trainee.getUsername());

        Trainee existing = traineeRepository.findByUsernameAndPassword(
                trainee.getUsername(), trainee.getPassword()
        ).get();

        existing.setDateOfBirth(trainee.getDateOfBirth());
        existing.setAddress(trainee.getAddress());

        log.info("Trainee updated: {}", existing);
        return existing;
    }

    @Override
    public void deleteById(Long id) {
        log.info("Deleting trainee by ID {}", id);
        traineeRepository.deleteById(id);
        log.info("Trainee with ID {} deleted", id);
    }

    @Override
    public void deleteByUsername(String username) {
        log.info("Deleting trainee by username '{}'", username);
        traineeRepository.deleteByUsername(username);
        log.info("Trainee with username '{}' deleted", username);
    }

    @Override
    public List<Trainee> selectAll() {
        log.info("Fetching all trainees");
        List<Trainee> trainees = traineeRepository.findAll();
        log.info("Fetched {} trainees", trainees.size());
        return trainees;
    }

    @Override
    public Trainee selectById(Long id) {
        log.info("Fetching trainee by ID {}", id);
        return traineeRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Trainee with ID {} not found", id);
                    return new UserNotFoundException(id);
                });
    }

    @Override
    public Trainee selectByIdAndTrainers(Long id) {
        Trainee trainee = traineeRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Trainee with ID {} not found", id);
                    return new UserNotFoundException(id);
                });
        trainee.setTrainers(traineeRepository.findAllByUsername(trainee.getUsername()));
        return trainee;
    }

    @Override
    public Trainee selectByUsername(String username) {
        log.info("Fetching trainee by username '{}'", username);
        return traineeRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.warn("Trainee with username '{}' not found", username);
                    return new UserNotFoundException(username);
                });
    }

    @Transactional
    @Override
    public Trainee changePasswordByUsername(String username, String password) {
        log.info("Changing password for username '{}'", username);
        Trainee trainee = selectByUsername(username);
        trainee.setPassword(password);
        log.info("Password changed for username '{}'", username);
        return trainee;
    }

    @Transactional
    @Override
    public Trainee changeActiveByUsername(String username) {
        log.info("Toggling active status for username '{}'", username);
        Trainee trainee = selectByUsername(username);
        trainee.setActive(!trainee.isActive());
        log.info("Active status changed to {} for username '{}'", trainee.isActive(), username);
        return trainee;
    }

    @Transactional
    @Override
    public void updateTraineeTrainers(String traineeUsername, List<Long> newTrainerIds) {
        log.info("Updating trainers for trainee with username '{}'", traineeUsername);

        Trainee trainee = traineeRepository.findByUsername(traineeUsername)
                .orElseThrow(() -> {
                    log.warn("Trainee with username '{}' not found", traineeUsername);
                    return new UserNotFoundException(traineeUsername);
                });

        Set<Trainer> newTrainers = new HashSet<>(trainerRepository.findAllById(newTrainerIds));
        trainee.setTrainers(newTrainers);
        traineeRepository.save(trainee);

        log.info("Trainers updated for trainee '{}'. New trainer IDs: {}", traineeUsername, newTrainerIds);
    }
}
