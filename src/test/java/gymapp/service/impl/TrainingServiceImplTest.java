package gymapp.service.impl;

import com.epam.gymapp.dto.TrainingDto;
import com.epam.gymapp.entity.Training;
import com.epam.gymapp.repo.TrainingRepository;
import com.epam.gymapp.service.impl.TrainingServiceImpl;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrainingServiceImplTest {
    @Mock
    private TrainingRepository trainingRepository;

    @Mock
    private EntityManager entityManager;

    private TrainingServiceImpl trainingService;

    @BeforeEach
    void setUp() {
        trainingService = new TrainingServiceImpl(trainingRepository);
        ReflectionTestUtils.setField(trainingService, "entityManager", entityManager);
    }

    @Test
    void create_shouldSaveTraining() {
        Training training = new Training();
        when(trainingRepository.save(training)).thenReturn(training);
        Training result = trainingService.create(training);
        assertEquals(training, result);
        verify(trainingRepository).save(training);
    }

    @Test
    void selectAll_shouldReturnAllTrainings() {
        List<Training> trainings = List.of(new Training(), new Training());
        when(trainingRepository.findAll()).thenReturn(trainings);
        List<Training> result = trainingService.selectAll();
        assertEquals(2, result.size());
        verify(trainingRepository).findAll();
    }

    @Test
    void getTraineeTrainingListByUsernameAndCriteria_shouldThrowException() {
        String username = "user";
        TrainingDto filter = new TrainingDto();
        when(entityManager.getCriteriaBuilder()).thenThrow(new UnsupportedOperationException());
        Assertions.assertThrows(UnsupportedOperationException.class, () -> {
            trainingService.getTraineeTrainingListByUsernameAndCriteria(username, filter);
        });
    }

    @Test
    void getTrainerTrainingListByUsernameAndCriteria_shouldThrowException() {
        String username = "trainer";
        TrainingDto filter = new TrainingDto();
        when(entityManager.getCriteriaBuilder()).thenThrow(new UnsupportedOperationException());
        Assertions.assertThrows(UnsupportedOperationException.class, () -> {
            trainingService.getTrainerTrainingListByUsernameAndCriteria(username, filter);
        });
    }

}
