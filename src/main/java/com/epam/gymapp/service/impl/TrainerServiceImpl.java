package com.epam.gymapp.service.impl;

import com.epam.gymapp.dao.impl.TrainerDaoImpl;
import com.epam.gymapp.entity.Trainer;
import com.epam.gymapp.service.TrainerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
public class TrainerServiceImpl implements TrainerService {
    @Autowired
    private TrainerDaoImpl trainerDaoImpl;
    private Map<String, Integer> usersWithSerialNumbers;

    @Override
    public Trainer create(Trainer trainer) {
        String username = trainer.getUsername();
        if (usersWithSerialNumbers.containsKey(username)) {
            int serial = usersWithSerialNumbers.get(username) + 1;
            usersWithSerialNumbers.put(username, serial);
            trainer.setUsername(username + serial);
            log.info("Username '{}' exists. Assigned new username: {}", username, trainer.getUsername());
        } else {
            usersWithSerialNumbers.put(username, 0);
            log.info("Username '{}' is new. Registered with serial 0.", username);
        }
        Trainer saved = trainerDaoImpl.save(trainer);
        log.info("Trainer created: {}", saved);
        return saved;
    }

    @Override
    public Trainer update(Long id, Trainer trainer) {
        log.info("Updating Trainer with id {}: {}", id, trainer);
        Trainer updated = trainerDaoImpl.update(id, trainer);
        log.info("Trainer updated: {}", updated);
        return updated;
    }

    @Override
    public List<Trainer> selectAll() {
        log.info("Fetching all trainers");
        List<Trainer> trainers = trainerDaoImpl.findAll();
        log.info("Found {} trainers", trainers.size());
        return trainers;
    }

    @Override
    public Optional<Trainer> selectById(Long id) {
        log.info("Fetching Trainer by id {}", id);
        Optional<Trainer> trainer = trainerDaoImpl.findById(id);
        if (trainer.isPresent()) {
            log.info("Found Trainer: {}", trainer.get());
        } else {
            log.warn("No Trainer found with id {}", id);
        }
        return trainer;
    }

    @Autowired
    public void setUsersWithSerialNumbers(Map<String, Integer> usersWithSerialNumbers) {
        this.usersWithSerialNumbers = usersWithSerialNumbers;
        log.info("Injected usersWithSerialNumbers map");
    }
}