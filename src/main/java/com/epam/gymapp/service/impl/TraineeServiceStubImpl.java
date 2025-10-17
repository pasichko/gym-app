package com.epam.gymapp.service.impl;

import com.epam.gymapp.dto.rest.RegistrationResponseDto;
import com.epam.gymapp.dto.rest.RegistrationTraineeRequestDto;
import com.epam.gymapp.dto.rest.TraineeProfileRequestDto;
import com.epam.gymapp.entity.Trainee;
import com.epam.gymapp.entity.Trainer;
import com.epam.gymapp.service.TraineeService;

import java.util.*;

public class TraineeServiceStubImpl implements TraineeService {
    private final Map<String, Trainee> trainees = new HashMap<>();
    private final Map<String, Trainer> trainers = new HashMap<>();

    public TraineeServiceStubImpl() {
        Trainer trainer = new Trainer();
        trainer.setUsername("Bob.Johnson");
        trainer.setFirstName("Best");
        trainer.setLastName("Trainer");
        trainers.put(trainer.getUsername(), trainer);
        Trainee trainee = new Trainee();
        trainee.setUsername("Alice.Smith");
        trainee.setTrainers(new HashSet<>(List.of(trainer)));
        trainee.setActive(true);
        trainees.put(trainee.getUsername(), trainee);
    }

    @Override
    public RegistrationResponseDto create(RegistrationTraineeRequestDto dto) {
        Trainee trainee = new Trainee();
        trainee.setUsername(dto.getFirstName() + "." + dto.getLastName());
        trainees.put(trainee.getUsername(), trainee);
        return new RegistrationResponseDto(trainee.getUsername(), "dummyPassword");
    }

    @Override
    public Trainee update(String username, TraineeProfileRequestDto dto) {
        Trainee trainee = trainees.get(username);
        if (trainee == null) throw new RuntimeException("Trainee not found");
        trainee.setFirstName(dto.getFirstName());
        trainee.setLastName(dto.getLastName());
        return trainee;
    }

    @Override
    public void deleteByUsername(String username) {
        trainees.remove(username);
    }

    @Override
    public Trainee selectByUsername(String username) {
        Trainee trainee = trainees.get(username);
        if (trainee == null) throw new RuntimeException("Trainee not found");
        return trainee;
    }

    @Override
    public Trainee changePasswordByUsername(String username, String password) {
        Trainee trainee = selectByUsername(username);
        trainee.setPassword(password);
        return trainee;
    }

    @Override
    public Trainee changeActiveByUsername(String username, Boolean isActive) {
        Trainee trainee = selectByUsername(username);
        trainee.setActive(isActive);
        return trainee;
    }

    @Override
    public List<Trainer> updateTraineeTrainers(String traineeUsername, List<String> newTrainerUsernames) {
        Trainee trainee = selectByUsername(traineeUsername);
        List<Trainer> newTrainers = newTrainerUsernames.stream()
                .map(trainers::get)
                .filter(Objects::nonNull)
                .toList();
        trainee.setTrainers(new HashSet<>(newTrainers));
        return newTrainers;
    }
}
