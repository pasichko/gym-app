package com.epam.gymapp.service.impl;

import com.epam.gymapp.dao.impl.TraineeDaoImpl;
import com.epam.gymapp.entity.Trainee;
import com.epam.gymapp.service.TraineeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
public class TraineeServiceImpl implements TraineeService {
    @Autowired
    private TraineeDaoImpl traineeDaoImpl;
    private Map<String, Integer> usersWithSerialNumbers;

    @Override
    public Trainee create(Trainee trainee) {
        String username = trainee.getUsername();
        if (usersWithSerialNumbers.containsKey(username)) {
            int serial = usersWithSerialNumbers.get(username) + 1;
            usersWithSerialNumbers.put(username, serial);
            trainee.setUsername(username + serial);
            log.info("Username '{}' exists. Assigned new username: {}", username, trainee.getUsername());
        } else {
            usersWithSerialNumbers.put(username, 0);
            log.info("Username '{}' is new. Registered with serial 0.", username);
        }
        Trainee saved = traineeDaoImpl.save(trainee);
        log.info("Trainee created: {}", saved);
        return saved;
    }

    @Override
    public Trainee update(Long id, Trainee trainee) {
        log.info("Updating Trainee with id {}: {}", id, trainee);
        Trainee updated = traineeDaoImpl.update(id, trainee);
        log.info("Trainee updated: {}", updated);
        return updated;
    }

    @Override
    public void delete(Long id) {
        log.info("Deleting Trainee with id {}", id);
        traineeDaoImpl.delete(id);
        log.info("Trainee with id {} deleted", id);
    }

    @Override
    public List<Trainee> selectAll() {
        log.info("Fetching all trainees");
        List<Trainee> trainees = traineeDaoImpl.findAll();
        log.info("Found {} trainees", trainees.size());
        return trainees;
    }

    @Override
    public Optional<Trainee> selectById(Long id) {
        log.info("Fetching Trainee by id {}", id);
        Optional<Trainee> trainee = traineeDaoImpl.findById(id);
        if (trainee.isPresent()) {
            log.info("Found Trainee: {}", trainee.get());
        } else {
            log.warn("No Trainee found with id {}", id);
        }
        return trainee;
    }

    @Autowired
    public void setUsersWithSerialNumbers(Map<String, Integer> usersWithSerialNumbers) {
        this.usersWithSerialNumbers = usersWithSerialNumbers;
        log.info("Injected usersWithSerialNumbers map");
    }
}
