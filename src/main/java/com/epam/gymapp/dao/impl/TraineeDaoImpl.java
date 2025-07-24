package com.epam.gymapp.dao.impl;

import com.epam.gymapp.dao.TraineeDao;
import com.epam.gymapp.entity.Trainee;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.*;

@Slf4j
@Repository
public class TraineeDaoImpl implements TraineeDao {
    private Map<Long, Trainee> storage;

    @Autowired
    public void setTraineeStorage(Map<Long, Trainee> storage) {
        this.storage = storage;
        log.debug("Trainee storage has been injected. Current size: {}", storage.size());
    }

    @Override
    public Trainee save(Trainee trainee) {
        //storage.put(trainee.getUserId(), trainee);
        //log.info("Saved Trainee with ID: {}", trainee.getUserId());
        return trainee;
    }

    @Override
    public Trainee update(Long id, Trainee trainee) {
        if (!storage.containsKey(id)) {
            log.warn("Attempted to update non-existent Trainee with ID: {}", id);
            throw new NoSuchElementException("Trainee not found with ID: " + id);
        }
        storage.put(id, trainee);
        log.info("Updated Trainee with ID: {}", id);
        return trainee;
    }

    @Override
    public void delete(Long id) {
        if (!storage.containsKey(id)) {
            log.warn("Attempted to delete non-existent Trainee with ID: {}", id);
            throw new NoSuchElementException("Trainee not found with ID: " + id);
        }
        storage.remove(id);
        log.info("Deleted Trainee with ID: {}", id);
    }

    @Override
    public List<Trainee> findAll() {
        log.debug("Retrieving all Trainees. Total count: {}", storage.size());
        return new ArrayList<>(storage.values());
    }

    @Override
    public Optional<Trainee> findById(Long id) {
        Optional<Trainee> result = Optional.ofNullable(storage.get(id));
        if (result.isPresent()) {
            log.debug("Found Trainee with ID: {}", id);
        } else {
            log.debug("No Trainee found with ID: {}", id);
        }
        return result;
    }
}
