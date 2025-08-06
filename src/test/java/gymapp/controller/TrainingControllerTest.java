package gymapp.controller;

import com.epam.gymapp.controller.TrainingController;
import com.epam.gymapp.dto.TrainingDto;
import com.epam.gymapp.dto.rest.TraineeTrainingResponseDto;
import com.epam.gymapp.dto.rest.TrainerTrainingResponseDto;
import com.epam.gymapp.dto.rest.TrainingRequestDto;
import com.epam.gymapp.entity.*;
import com.epam.gymapp.service.TrainingService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TrainingControllerTest {
    @Mock
    private TrainingService trainingService;

    @InjectMocks
    private TrainingController trainingController;

    @Test
    void testGetTraineeTrainingListByCriteria() {
        String username = "trainee1";
        LocalDate from = LocalDate.of(2025, 1, 1);
        LocalDate to = LocalDate.of(2025, 12, 31);
        String trainerName = "John Doe";
        String trainingTypeName = "Cardio";
        TrainingType trainingType = new TrainingType();
        trainingType.setName(Type.CARDIO);
        Training training = new Training();
        training.setDate(LocalDate.of(2025, 5, 5));
        training.setTrainingType(trainingType);
        Trainer trainer = new Trainer();
        trainer.setFirstName("John");
        trainer.setLastName("Doe");
        training.setTrainer(trainer);
        Trainee trainee = new Trainee();
        trainee.setFirstName("Alice");
        trainee.setLastName("Smith");
        training.setTrainee(trainee);
        List<Training> mockTrainings = Collections.singletonList(training);
        when(trainingService.getTraineeTrainingListByUsernameAndCriteria(anyString(), any(TrainingDto.class)))
                .thenReturn(mockTrainings);
        ResponseEntity<List<TraineeTrainingResponseDto>> response = trainingController.getTraineeTrainingListByCriteria(
                username, from, to, trainerName, trainingTypeName);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().isEmpty());
        verify(trainingService).getTraineeTrainingListByUsernameAndCriteria(eq(username), any(TrainingDto.class));
    }

    @Test
    void testGetTrainerTrainingListByCriteria() {
        String username = "trainer1";
        LocalDate from = LocalDate.of(2025, 1, 1);
        LocalDate to = LocalDate.of(2025, 12, 31);
        String traineeName = "Jane Doe";
        String trainingType = "Strength";
        Training training = new Training();
        training.setDate(LocalDate.now());
        TrainingType type = new TrainingType();
        type.setName(Type.STRENGTH);
        training.setTrainingType(type);
        Trainee trainee = new Trainee();
        trainee.setFirstName("Jane");
        trainee.setLastName("Doe");
        training.setTrainee(trainee);
        List<Training> mockTrainings = Collections.singletonList(training);
        when(trainingService.getTrainerTrainingListByUsernameAndCriteria(anyString(), any(TrainingDto.class)))
                .thenReturn(mockTrainings);
        ResponseEntity<List<TrainerTrainingResponseDto>> response = trainingController.getTrainerTrainingListByCriteria(
                username, from, to, traineeName, trainingType);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        verify(trainingService).getTrainerTrainingListByUsernameAndCriteria(eq(username), any(TrainingDto.class));
    }

    @Test
    void testCreateTraining() {
        TrainingRequestDto requestDto = new TrainingRequestDto();
        ResponseEntity<Void> response = trainingController.create(requestDto);
        assertEquals(200, response.getStatusCodeValue());
        verify(trainingService).create(requestDto);
    }
}