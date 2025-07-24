package com.epam.gymapp.service.impl;

import com.epam.gymapp.dto.TrainingDto;
import com.epam.gymapp.entity.Training;
import com.epam.gymapp.repo.TrainingRepository;
import com.epam.gymapp.service.TrainingService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class TrainingServiceImpl implements TrainingService {
    private final TrainingRepository trainingRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public TrainingServiceImpl(TrainingRepository trainingRepository) {
        this.trainingRepository = trainingRepository;
    }

    @Override
    public Training create(Training training) {
        log.info("Creating new training: {}", training);
        Training saved = trainingRepository.save(training);
        log.info("Training created successfully: {}", saved);
        return saved;
    }

    @Override
    public List<Training> selectAll() {
        log.info("Fetching all trainings");
        List<Training> trainings = trainingRepository.findAll();
        log.info("Fetched {} trainings", trainings.size());
        return trainings;
    }

    @Override
    public List<Training> getTraineeTrainingListByUsernameAndCriteria(String username, TrainingDto filter) {
        log.info("Fetching trainings for trainee '{}' with filter: {}", username, filter);

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Training> cq = cb.createQuery(Training.class);
        Root<Training> trainingRoot = cq.from(Training.class);

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equal(trainingRoot.get("trainee").get("username"), username));

        if (filter.getFromDate() != null) {
            predicates.add(cb.greaterThanOrEqualTo(trainingRoot.get("date"), filter.getFromDate()));
        }
        if (filter.getToDate() != null) {
            predicates.add(cb.lessThanOrEqualTo(trainingRoot.get("date"), filter.getToDate()));
        }
        if (filter.getTrainerName() != null) {
            predicates.add(cb.equal(trainingRoot.get("trainer").get("name"), filter.getTrainerName()));
        }
        if (filter.getTrainingTypeName() != null) {
            predicates.add(cb.equal(trainingRoot.get("trainingType").get("name"), filter.getTrainingTypeName()));
        }

        cq.where(predicates.toArray(new Predicate[0]));
        List<Training> result = entityManager.createQuery(cq).getResultList();
        log.info("Found {} trainings for trainee '{}'", result.size(), username);

        return result;
    }

    @Override
    public List<Training> getTrainerTrainingListByUsernameAndCriteria(String username, TrainingDto filter) {
        log.info("Fetching trainings for trainer '{}' with filter: {}", username, filter);

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Training> cq = cb.createQuery(Training.class);
        Root<Training> trainingRoot = cq.from(Training.class);

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equal(trainingRoot.get("trainer").get("username"), username));

        if (filter.getFromDate() != null) {
            predicates.add(cb.greaterThanOrEqualTo(trainingRoot.get("date"), filter.getFromDate()));
        }
        if (filter.getToDate() != null) {
            predicates.add(cb.lessThanOrEqualTo(trainingRoot.get("date"), filter.getToDate()));
        }
        if (filter.getTraineeName() != null) {
            predicates.add(cb.equal(trainingRoot.get("trainee").get("name"), filter.getTraineeName()));
        }

        cq.where(predicates.toArray(new Predicate[0]));
        List<Training> result = entityManager.createQuery(cq).getResultList();
        log.info("Found {} trainings for trainer '{}'", result.size(), username);

        return result;
    }
}
