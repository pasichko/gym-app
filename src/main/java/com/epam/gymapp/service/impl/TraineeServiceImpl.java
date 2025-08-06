package com.epam.gymapp.service.impl;

import com.epam.gymapp.dto.rest.RegistrationTraineeRequestDto;
import com.epam.gymapp.dto.rest.TraineeProfileRequestDto;
import com.epam.gymapp.entity.Trainee;
import com.epam.gymapp.entity.Trainer;
import com.epam.gymapp.exception.UserNotFoundException;
import com.epam.gymapp.repo.TraineeRepository;
import com.epam.gymapp.repo.TrainerRepository;
import com.epam.gymapp.service.TraineeService;
import com.epam.gymapp.util.Utils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static com.epam.gymapp.mapper.TraineeMapper.formatter;


@Slf4j
@RequiredArgsConstructor
@Service
public class TraineeServiceImpl implements TraineeService {
    private final Map<String, Integer> usersWithSerialNumbers;
    private final TraineeRepository traineeRepository;
    private final TrainerRepository trainerRepository;

    @Override
    public Trainee create(RegistrationTraineeRequestDto dto) {
        log.info("Creating new Trainee with data: {}", dto);

        final String baseUsername = Utils.createUsername(dto.getFirstName(), dto.getLastName());
        String username = baseUsername;

        if (usersWithSerialNumbers.containsKey(username)) {
            int serial = usersWithSerialNumbers.get(username) + 1;
            usersWithSerialNumbers.put(username, serial);
            username = baseUsername + serial;
            log.debug("Username exists, new generated username: {}", username);
        } else {
            usersWithSerialNumbers.put(username, 0);
            log.debug("Username is unique, assigned: {}", username);
        }

        Trainee trainee = new Trainee();
        trainee.setUsername(username);
        trainee.setFirstName(dto.getFirstName());
        trainee.setLastName(dto.getLastName());
        trainee.setAddress(dto.getAddress());
        trainee.setPassword(Utils.generatePassword());

        if (dto.getDateOfBirth() != null) {
            trainee.setDateOfBirth(LocalDate.parse(dto.getDateOfBirth(), formatter));
        }

        Trainee saved = traineeRepository.save(trainee);
        log.info("Saved new Trainee: {}", saved.getUsername());
        return saved;
    }

    @Transactional
    @Override
    public Trainee update(String username, TraineeProfileRequestDto dto) {
        log.info("Updating Trainee with username: {}", username);
        Trainee existing = traineeRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.error("Trainee not found for username: {}", username);
                    return new UserNotFoundException(username);
                });

        if (existing.getFirstName().equals(dto.getFirstName())
                && existing.getLastName().equals(dto.getLastName())) {
            log.debug("First and last name unchanged, keeping username: {}", existing.getUsername());
        } else {
            String newUsername = Utils.createUsername(dto.getFirstName(), dto.getLastName());
            if (usersWithSerialNumbers.containsKey(newUsername)) {
                int serial = usersWithSerialNumbers.get(newUsername) + 1;
                usersWithSerialNumbers.put(newUsername, serial);
                newUsername = newUsername + serial;
            } else {
                usersWithSerialNumbers.put(newUsername, 0);
            }
            existing.setUsername(newUsername);
            log.debug("Username changed to: {}", newUsername);
        }

        existing.setFirstName(dto.getFirstName());
        existing.setLastName(dto.getLastName());
        existing.setDateOfBirth(LocalDate.parse(dto.getDateOfBirth(), formatter));
        existing.setAddress(dto.getAddress());
        existing.setActive(dto.getIsActive());

        log.info("Trainee updated: {}", existing.getUsername());
        return existing;
    }

    @Override
    public void deleteById(Long id) {
        log.info("Deleting Trainee by ID: {}", id);
        traineeRepository.deleteById(id);
    }

    @Transactional
    @Override
    public void deleteByUsername(String username) {
        log.info("Deleting Trainee by username: {}", username);
        Trainee trainee = traineeRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.error("Trainee not found for deletion: {}", username);
                    return new UserNotFoundException(username);
                });
        traineeRepository.delete(trainee);
        log.info("Deleted Trainee: {}", username);
    }

    @Override
    public List<Trainee> selectAll() {
        log.info("Selecting all Trainees");
        return traineeRepository.findAll();
    }

    @Override
    public Trainee selectById(Long id) {
        log.info("Selecting Trainee by ID: {}", id);
        return traineeRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Trainee not found by ID: {}", id);
                    return new UserNotFoundException(id);
                });
    }

    @Override
    public Trainee selectByIdAndTrainers(Long id) {
        log.info("Selecting Trainee by ID and loading trainers: {}", id);
        Trainee trainee = traineeRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Trainee not found by ID: {}", id);
                    return new UserNotFoundException(id);
                });

        Set<Trainer> trainers = traineeRepository.findAllByUsername(trainee.getUsername());
        trainee.setTrainers(trainers);
        log.debug("Loaded {} trainers for Trainee {}", trainers.size(), trainee.getUsername());
        return trainee;
    }

    @Override
    public Trainee selectByUsername(String username) {
        log.info("Selecting Trainee by username: {}", username);
        return traineeRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.error("Trainee not found by username: {}", username);
                    return new UserNotFoundException(username);
                });
    }

    @Transactional
    @Override
    public Trainee changePasswordByUsername(String username, String password) {
        log.info("Changing password for Trainee: {}", username);
        Trainee trainee = selectByUsername(username);
        trainee.setPassword(password);
        log.debug("Password updated for {}", username);
        return trainee;
    }

    @Transactional
    @Override
    public Trainee changeActiveByUsername(String username, Boolean isActive) {
        log.info("Changing active status for {} to {}", username, isActive);
        Trainee trainee = selectByUsername(username);
        trainee.setActive(isActive);
        return trainee;
    }

    @Transactional
    @Override
    public List<Trainer> updateTraineeTrainers(String traineeUsername, List<String> newTrainerUsernames) {
        log.info("Updating trainers for Trainee: {}, new trainers: {}", traineeUsername, newTrainerUsernames);

        Trainee trainee = traineeRepository.findByUsername(traineeUsername)
                .orElseThrow(() -> {
                    log.error("Trainee not found when updating trainers: {}", traineeUsername);
                    return new UserNotFoundException(traineeUsername);
                });

        List<Trainer> newTrainers = trainerRepository.findByUsernameIn(newTrainerUsernames);
        if (newTrainers.size() != newTrainerUsernames.size()) {
            Set<String> foundUsernames = newTrainers.stream().map(Trainer::getUsername).collect(Collectors.toSet());

            List<String> notFound = newTrainerUsernames.stream()
                    .filter(username -> !foundUsernames.contains(username))
                    .toList();

            log.error("Some trainers not found: {}", notFound);
            throw new UserNotFoundException("Trainers not found: " + notFound);
        }

        trainee.setTrainers(new HashSet<>(newTrainers));
        traineeRepository.save(trainee);

        log.info("Updated trainers for Trainee {}: {}", traineeUsername, newTrainerUsernames);
        return newTrainers;
    }
}


