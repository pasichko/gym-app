package com.epam.gymapp;

import com.epam.gymapp.entity.Trainee;
import com.epam.gymapp.entity.Trainer;
import com.epam.gymapp.entity.Training;
import com.epam.gymapp.entity.Type;
import com.epam.gymapp.service.impl.TraineeServiceImpl;
import com.epam.gymapp.service.impl.TrainerServiceImpl;
import com.epam.gymapp.service.impl.TrainingServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@Component
public class Facade {
    private final TraineeServiceImpl traineeService;
    private final TrainerServiceImpl trainerService;
    private final TrainingServiceImpl trainingService;

    public Facade(TraineeServiceImpl traineeService,
                  TrainerServiceImpl trainerService,
                  TrainingServiceImpl trainingService) {
        this.traineeService = traineeService;
        this.trainerService = trainerService;
        this.trainingService = trainingService;
    }

    public void createTraining() {
        log.info("Starting to create trainee");
        Trainee trainee = new Trainee("Max", "Borysov", true, LocalDate.now(), "Kyiv", 5L);
        traineeService.create(trainee);
        log.info("Trainee created: {}", trainee);
        log.info("Starting to create trainer");
        Trainer trainer = new Trainer("Serhii", "Shapoval", true, "Powerlifting", 3L);
        trainerService.create(trainer);
        log.info("Trainer created: {}", trainer);
        log.info("Starting to create training");
        Training training = new Training(trainee, trainer, "Morning training", Type.STRETCHING, LocalDate.now(), Duration.ofDays(1));
        trainingService.create(training);
        log.info("Training created: {}", training);
        List<Training> allTrainings = trainingService.selectAll();
        log.info("All trainings: {}", allTrainings);
    }
}