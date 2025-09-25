package com.epam.gymapp.service.impl;

import com.epam.gymapp.dto.TrainingDto;
import com.epam.gymapp.dto.rest.TrainingRequestDto;
import com.epam.gymapp.entity.Trainee;
import com.epam.gymapp.entity.Trainer;
import com.epam.gymapp.entity.Training;
import com.epam.gymapp.exception.UserNotFoundException;
import com.epam.gymapp.mapper.TraineeMapper;
import com.epam.gymapp.metrics.TrainingMetrics;
import com.epam.gymapp.metrics.TrainingTimer;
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

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@RequiredArgsConstructor
@Service
public class TrainingServiceImpl implements TrainingService {
    private final TrainingRepository trainingRepository;
    private final TraineeRepository traineeRepository;
    private final TrainerRepository trainerRepository;
    private final TrainingMetrics metrics;
    private final TrainingTimer timer;

    @PersistenceContext
    private EntityManager entityManager;

    @Transactional
    @Override
    public Training create(TrainingRequestDto dto) {
        return timer.record(() -> {
            log.info("Creating training with request: {}", dto);

            Trainee trainee = traineeRepository
                    .findByUsername(dto.getTraineeUsername())
                    .orElseThrow(() -> {
                        log.warn("Trainee with username {} not found", dto.getTraineeUsername());
                        return new UserNotFoundException(dto.getTraineeUsername());
                    });

            Trainer trainer = trainerRepository
                    .findByUsername(dto.getTrainerUsername())
                    .orElseThrow(() -> {
                        log.warn("Trainer with username {} not found", dto.getTrainerUsername());
                        return new UserNotFoundException(dto.getTrainerUsername());
                    });

            trainee.addTrainer(trainer);
            log.debug("Added trainer {} to trainee {}", trainer.getUsername(), trainee.getUsername());

            Training training = new Training(
                    trainee,
                    trainer,
                    dto.getName(),
                    trainer.getSpecialization(),
                    LocalDate.parse(dto.getDate(), TraineeMapper.formatter),
                    dto.getDuration()
            );

            Training savedTraining = trainingRepository.save(training);
            log.info("Training created: {}", savedTraining);

            metrics.incrementCreated();

            return savedTraining;
        });
    }

    @Override
    public List<Training> selectAll() {
        log.info("Fetching all trainings");
        List<Training> trainings = trainingRepository.findAll();
        log.debug("Found {} trainings", trainings.size());
        return trainings;
    }

    @Transactional
    @Override
    public List<Training> getTraineeTrainingListByUsernameAndCriteria(String username, TrainingDto filter) {
        log.info("Fetching trainee trainings for username {} with filter {}", username, filter);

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

        log.info("Found {} trainings for trainee {}", result.size(), username);
        return result;
    }

    @Transactional
    @Override
    public List<Training> getTrainerTrainingListByUsernameAndCriteria(String username, TrainingDto filter) {
        log.info("Fetching trainer trainings for username {} with filter {}", username, filter);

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

        log.info("Found {} trainings for trainer {}", result.size(), username);
        return result;
    }

    @Override
    public void deleteTrainingById(Long id) {
        if (!trainingRepository.existsById(id)) {
            throw new IllegalArgumentException("Training with id " + id + " not found.");
        }
        trainingRepository.deleteById(id);
    }

    @Override
    public Training getTrainingById(Long id) {
        return trainingRepository.findById(id).orElseThrow(()
                -> new IllegalArgumentException("Training with id " + id + " not found"));
    }
}
