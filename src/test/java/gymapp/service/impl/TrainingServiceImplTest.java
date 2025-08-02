package gymapp.service.impl;

import com.epam.gymapp.dto.TrainingDto;
import com.epam.gymapp.entity.Trainee;
import com.epam.gymapp.entity.Trainer;
import com.epam.gymapp.entity.Training;
import com.epam.gymapp.repo.TraineeRepository;
import com.epam.gymapp.repo.TrainerRepository;
import com.epam.gymapp.repo.TrainingRepository;
import com.epam.gymapp.service.impl.TrainingServiceImpl;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrainingServiceImplTest {

    @Mock
    private TrainingRepository trainingRepository;

    @Mock
    private TraineeRepository traineeRepository;

    @Mock
    private TrainerRepository trainerRepository;

    @Mock
    private EntityManager entityManager;

    @Mock
    private CriteriaBuilder criteriaBuilder;

    @Mock
    private CriteriaQuery<Training> criteriaQuery;

    @Mock
    private Root<Training> root;

    @Mock
    private TypedQuery<Training> typedQuery;

    private TrainingServiceImpl trainingService;

    @BeforeEach
    void setUp() {
        trainingService = new TrainingServiceImpl(trainingRepository, traineeRepository, trainerRepository);
        ReflectionTestUtils.setField(trainingService, "entityManager", entityManager);
    }

    @Test
    void create_shouldSaveTraining_andSaveTraineeAndTrainer() {
        Training training = new Training();
        Trainee trainee = new Trainee();
        Trainer trainer = new Trainer();

        training.setTrainee(trainee);
        training.setTrainer(trainer);

        when(traineeRepository.save(trainee)).thenReturn(trainee);
        when(trainerRepository.save(trainer)).thenReturn(trainer);
        when(trainingRepository.save(training)).thenReturn(training);

        Training result = trainingService.create(training);

        assertEquals(training, result);
        verify(traineeRepository).save(trainee);
        verify(trainerRepository).save(trainer);
        verify(trainingRepository).save(training);
        assertTrue(trainee.getTrainers().contains(trainer));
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
    void getTraineeTrainingListByUsernameAndCriteria_shouldThrowException_whenCriteriaBuilderFails() {
        when(entityManager.getCriteriaBuilder()).thenThrow(new UnsupportedOperationException());
        TrainingDto filter = new TrainingDto();

        assertThrows(UnsupportedOperationException.class, () ->
                trainingService.getTraineeTrainingListByUsernameAndCriteria("user", filter));
    }

    @Test
    void getTrainerTrainingListByUsernameAndCriteria_shouldThrowException_whenCriteriaBuilderFails() {
        when(entityManager.getCriteriaBuilder()).thenThrow(new UnsupportedOperationException());
        TrainingDto filter = new TrainingDto();

        assertThrows(UnsupportedOperationException.class, () ->
                trainingService.getTrainerTrainingListByUsernameAndCriteria("trainer", filter));
    }
}
