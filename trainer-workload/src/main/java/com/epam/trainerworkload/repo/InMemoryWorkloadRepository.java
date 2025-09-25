package com.epam.trainerworkload.repo;

import com.epam.trainerworkload.entity.TrainerWorkload;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class InMemoryWorkloadRepository {
    private final Map<String, TrainerWorkload> workloadStorage = new HashMap<>();

    private String generateKey(String trainerUsername, int year, int month) {
        return trainerUsername + "_" + year + "_" + month;
    }

    public Optional<TrainerWorkload> findByTrainerUsernameAndYearAndMonth(String trainerUsername, int year, int month) {
        String key = generateKey(trainerUsername, year, month);
        return Optional.ofNullable(workloadStorage.get(key));
    }

    public void save(TrainerWorkload workload) {
        String key = generateKey(workload.getTrainerUsername(), workload.getYear(), workload.getMonth());
        workloadStorage.put(key, workload);
    }

    public void delete(TrainerWorkload workload) {
        String key = generateKey(workload.getTrainerUsername(), workload.getYear(), workload.getMonth());
        workloadStorage.remove(key);
    }

    public List<TrainerWorkload> findAll() {
        return new ArrayList<>(workloadStorage.values());
    }
}