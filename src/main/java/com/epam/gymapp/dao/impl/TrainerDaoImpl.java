package com.epam.gymapp.dao.impl;

import com.epam.gymapp.dao.TrainerDao;
import com.epam.gymapp.entity.Trainer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.*;

@Slf4j
@Repository
public class TrainerDaoImpl implements TrainerDao {
    private Map<Long, Trainer> storage;

    @Autowired
    public void setTrainerStorage(Map<Long, Trainer> storage) {
        this.storage = storage;
        log.debug("Trainer storage injected. Current size: {}", storage.size());
    }

    @Override
    public Trainer save(Trainer trainer) {
        //storage.put(trainer.getUserId(), trainer);
        //log.info("Saved Trainer with ID: {}", trainer.getUserId());
        return trainer;
    }

    @Override
    public Trainer update(Long id, Trainer trainer) {
        if (!storage.containsKey(id)) {
            log.warn("Attempt to update non-existent Trainer with ID: {}", id);
            throw new NoSuchElementException("Trainer not found with ID: " + id);
        }
        storage.put(id, trainer);
        log.info("Updated Trainer with ID: {}", id);
        return trainer;
    }

    @Override
    public void delete(Long id) {
        if (!storage.containsKey(id)) {
            log.warn("Attempt to delete non-existent Trainer with ID: {}", id);
            throw new NoSuchElementException("Trainer not found with ID: " + id);
        }
        storage.remove(id);
        log.info("Deleted Trainer with ID: {}", id);
    }

    @Override
    public List<Trainer> findAll() {
        log.debug("Retrieving all Trainers. Total count: {}", storage.size());
        return new ArrayList<>(storage.values());
    }

    @Override
    public Optional<Trainer> findById(Long id) {
        Optional<Trainer> result = Optional.ofNullable(storage.get(id));
        if (result.isPresent()) {
            log.debug("Found Trainer with ID: {}", id);
        } else {
            log.debug("No Trainer found with ID: {}", id);
        }
        return result;
    }
}
