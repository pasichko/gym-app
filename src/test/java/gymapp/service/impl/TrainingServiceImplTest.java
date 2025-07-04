package gymapp.service.impl;

import com.epam.gymapp.dao.impl.TrainingDaoImpl;
import com.epam.gymapp.entity.Trainee;
import com.epam.gymapp.entity.Trainer;
import com.epam.gymapp.entity.Training;
import com.epam.gymapp.entity.Type;
import com.epam.gymapp.service.impl.TrainingServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TrainingServiceImplTest {
    @Mock
    private TrainingDaoImpl trainingDao;
    private TrainingServiceImpl trainingService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        trainingService = new TrainingServiceImpl();
        ReflectionTestUtils.setField(trainingService, "trainingDaoImpl", trainingDao);
    }

    @Test
    void testCreate() {
        Trainee trainee = new Trainee("Max", "Borysov", true, LocalDate.of(1990,1,1), "Kyiv", 1L);
        Trainer trainer = new Trainer("Serhii", "Shapoval", true, "Powerlifting", 2L);
        Training training = new Training(trainee, trainer, "Morning training", Type.STRETCHING, LocalDate.now(), Duration.ofHours(1));
        when(trainingDao.save(training)).thenReturn(training);
        Training result = trainingService.create(training);
        assertEquals(training, result);
        verify(trainingDao).save(training);
    }

    @Test
    void testSelectAll() {
        Trainee trainee = new Trainee("Max", "Borysov", true, LocalDate.of(1990,1,1), "Kyiv", 1L);
        Trainer trainer = new Trainer("Serhii", "Shapoval", true, "Powerlifting", 2L);
        Training training1 = new Training(trainee, trainer, "Morning training", Type.STRETCHING, LocalDate.now(), Duration.ofHours(1));
        Training training2 = new Training(trainee, trainer, "Evening training", Type.CARDIO, LocalDate.now(), Duration.ofHours(2));
        List<Training> trainings = List.of(training1, training2);
        when(trainingDao.findAll()).thenReturn(trainings);
        List<Training> result = trainingService.selectAll();
        assertEquals(2, result.size());
        assertTrue(result.contains(training1));
        assertTrue(result.contains(training2));
        verify(trainingDao).findAll();
    }
}
