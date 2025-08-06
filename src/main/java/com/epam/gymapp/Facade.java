package com.epam.gymapp;

import com.epam.gymapp.entity.*;
import com.epam.gymapp.service.TrainingService;
import com.epam.gymapp.service.TrainingTypeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;

@RequiredArgsConstructor
@Slf4j
public class Facade {
    private final TrainingService trainingService;
    private final TrainingTypeService trainingTypeService;

    public void createTraining() {
        TrainingType yoga = trainingTypeService.selectByName(Type.YOGA);
        TrainingType crossfit = trainingTypeService.selectByName(Type.CROSSFIT);

        Trainee trainee = new Trainee("Max", "Borysov", true, LocalDate.now(), "Kyiv");
        Trainer trainer = new Trainer("Serhii", "Shapoval", true, crossfit);

        Training training = new Training(trainee, trainer, "Morning training", yoga, LocalDate.now(), 60);
        //trainingService.create(training);
    }
}
