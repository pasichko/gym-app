package com.epam.gymapp.service.impl;

import com.epam.gymapp.dto.rest.TrainingRequestDto;
import com.epam.gymapp.entity.*;
import com.epam.gymapp.exception.UserNotFoundException;
import com.epam.gymapp.metrics.TrainingMetrics;
import com.epam.gymapp.metrics.TrainingTimer;
import com.epam.gymapp.repo.TraineeRepository;
import com.epam.gymapp.repo.TrainerRepository;
import com.epam.gymapp.repo.TrainingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrainingServiceImplTest {
    @InjectMocks
    private TrainingServiceImpl trainingService;

    @Mock
    private TrainingRepository trainingRepository;

    @Mock
    private TraineeRepository traineeRepository;

    @Mock
    private TrainerRepository trainerRepository;

    @Mock
    private TrainingTimer timer;

    @Mock
    private TrainingMetrics metrics;

    @Test
    void testCreateTraining_success() {
        TrainingRequestDto dto = new TrainingRequestDto();
        dto.setTraineeUsername("trainee");
        dto.setTrainerUsername("trainer");
        dto.setName("Cardio");
        dto.setDate("08/10/2025");
        dto.setDuration(45);

        Trainee trainee = new Trainee();
        Trainer trainer = new Trainer();
        trainer.setSpecialization(new TrainingType(Type.CARDIO));

        when(traineeRepository.findByUsername("trainee")).thenReturn(Optional.of(trainee));
        when(trainerRepository.findByUsername("trainer")).thenReturn(Optional.of(trainer));
        when(trainingRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(timer.record(any())).thenAnswer(invocation -> {
            Supplier<?> supplier = invocation.getArgument(0);
            return supplier.get();
        });

        Training result = trainingService.create(dto);

        assertEquals("Cardio", result.getName());
        assertEquals(45, result.getDuration());
        assertNotNull(result.getDate());
    }

    @Test
    void testCreateTraining_traineeNotFound() {
        TrainingRequestDto dto = new TrainingRequestDto();
        dto.setTraineeUsername("missing");

        when(traineeRepository.findByUsername("missing")).thenReturn(Optional.empty());

        when(timer.record(any())).thenAnswer(invocation -> {
            Supplier<?> supplier = invocation.getArgument(0);
            return supplier.get();
        });

        assertThrows(UserNotFoundException.class, () -> trainingService.create(dto));
    }

    @Test
    void testCreateTraining_trainerNotFound() {
        TrainingRequestDto dto = new TrainingRequestDto();
        dto.setTraineeUsername("trainee");
        dto.setTrainerUsername("missing");

        when(traineeRepository.findByUsername("trainee")).thenReturn(Optional.of(new Trainee()));
        when(trainerRepository.findByUsername("missing")).thenReturn(Optional.empty());

        when(timer.record(any())).thenAnswer(invocation -> {
            Supplier<?> supplier = invocation.getArgument(0);
            return supplier.get();
        });

        assertThrows(UserNotFoundException.class, () -> trainingService.create(dto));
    }

    @Test
    void testSelectAllTrainings() {
        List<Training> trainings = List.of(new Training(), new Training());
        when(trainingRepository.findAll()).thenReturn(trainings);

        List<Training> result = trainingService.selectAll();
        assertEquals(2, result.size());
    }
}
