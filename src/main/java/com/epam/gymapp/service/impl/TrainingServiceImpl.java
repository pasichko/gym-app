package com.epam.gymapp.service.impl;

import com.epam.gymapp.dto.TrainingDto;
import com.epam.gymapp.entity.Trainee;
import com.epam.gymapp.entity.Trainer;
import com.epam.gymapp.entity.Training;
import com.epam.gymapp.repo.TraineeRepository;
import com.epam.gymapp.repo.TrainerRepository;
import com.epam.gymapp.repo.TrainingRepository;
import com.epam.gymapp.service.TrainingService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@RequiredArgsConstructor
@Service
public class TrainingServiceImpl implements TrainingService {
    private final TrainingRepository trainingRepository;
    private final TraineeRepository traineeRepository;
    private final TrainerRepository trainerRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Transactional
    @Override
    public Training create(Training training) {
        log.info("Creating training: {}", training);
        Trainee trainee = training.getTrainee();
        Trainer trainer = training.getTrainer();

        log.debug("Saving trainee: {}", trainee);
        traineeRepository.save(trainee);

        log.debug("Saving trainer: {}", trainer);
        trainerRepository.save(trainer);

        log.debug("Adding trainer to trainee");
        trainee.addTrainer(trainer);

        Training savedTraining = trainingRepository.save(training);
        log.info("Training created successfully: {}", savedTraining);
        return savedTraining;
    }

    @Override
    public List<Training> selectAll() {
        log.info("Fetching all trainings");
        List<Training> trainings = trainingRepository.findAll();
        log.info("Fetched {} trainings", trainings.size());
        return trainings;
    }

    @Transactional
    @Override
    public List<Training> getTraineeTrainingListByUsernameAndCriteria(String username, TrainingDto filter) {
        log.info("Fetching trainings for trainee '{}' with filter: {}", username, filter);

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Training> cq = cb.createQuery(Training.class);
        Root<Training> trainingRoot = cq.from(Training.class);

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equal(trainingRoot.get("trainee").get("username"), username));
        log.debug("Added predicate: trainee username equals {}", username);

        if (filter.getFromDate() != null) {
            predicates.add(cb.greaterThanOrEqualTo(trainingRoot.get("date"), filter.getFromDate()));
            log.debug("Added predicate: date >= {}", filter.getFromDate());
        }
        if (filter.getToDate() != null) {
            predicates.add(cb.lessThanOrEqualTo(trainingRoot.get("date"), filter.getToDate()));
            log.debug("Added predicate: date <= {}", filter.getToDate());
        }
        if (filter.getTrainerName() != null) {
            predicates.add(cb.equal(trainingRoot.get("trainer").get("name"), filter.getTrainerName()));
            log.debug("Added predicate: trainer name equals {}", filter.getTrainerName());
        }
        if (filter.getTrainingTypeName() != null) {
            predicates.add(cb.equal(trainingRoot.get("trainingType").get("name"), filter.getTrainingTypeName()));
            log.debug("Added predicate: training type name equals {}", filter.getTrainingTypeName());
        }

        cq.where(predicates.toArray(new Predicate[0]));
        List<Training> result = entityManager.createQuery(cq).getResultList();
        log.info("Found {} trainings for trainee '{}'", result.size(), username);

        return result;
    }

    @Transactional
    @Override
    public List<Training> getTrainerTrainingListByUsernameAndCriteria(String username, TrainingDto filter) {
        log.info("Fetching trainings for trainer '{}' with filter: {}", username, filter);

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Training> cq = cb.createQuery(Training.class);
        Root<Training> trainingRoot = cq.from(Training.class);

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equal(trainingRoot.get("trainer").get("username"), username));
        log.debug("Added predicate: trainer username equals {}", username);

        if (filter.getFromDate() != null) {
            predicates.add(cb.greaterThanOrEqualTo(trainingRoot.get("date"), filter.getFromDate()));
            log.debug("Added predicate: date >= {}", filter.getFromDate());
        }
        if (filter.getToDate() != null) {
            predicates.add(cb.lessThanOrEqualTo(trainingRoot.get("date"), filter.getToDate()));
            log.debug("Added predicate: date <= {}", filter.getToDate());
        }
        if (filter.getTraineeName() != null) {
            predicates.add(cb.equal(trainingRoot.get("trainee").get("name"), filter.getTraineeName()));
            log.debug("Added predicate: trainee name equals {}", filter.getTraineeName());
        }

        cq.where(predicates.toArray(new Predicate[0]));
        List<Training> result = entityManager.createQuery(cq).getResultList();
        log.info("Found {} trainings for trainer '{}'", result.size(), username);

        return result;
    }
}
