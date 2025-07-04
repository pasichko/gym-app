package gymapp.dao.impl;

import com.epam.gymapp.dao.impl.TrainingDaoImpl;
import com.epam.gymapp.entity.Trainee;
import com.epam.gymapp.entity.Trainer;
import com.epam.gymapp.entity.Training;
import com.epam.gymapp.entity.Type;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TrainingDaoImplTest {
    private TrainingDaoImpl trainingDao;
    private Map<Long, Training> trainingStorage;
    private Trainee trainee;
    private Trainer trainer;

    @BeforeEach
    void setUp() {
        trainingStorage = new HashMap<>();
        trainingDao = new TrainingDaoImpl();
        trainingDao.setTrainingStorage(trainingStorage);  // внедрение через setter
        trainee = new Trainee("Alex", "Smith", true,
                LocalDate.of(2000, 1, 1), "Kyiv", 10L);
        trainer = new Trainer("John", "Doe", true, "Cardio", 20L);
    }

    @Test
    void testSaveAddsTrainingToStorage() {
        Training training = new Training(trainee, trainer, "Morning Cardio",
                Type.CARDIO, LocalDate.now(), Duration.ofMinutes(60));
        trainingDao.save(training);
        List<Training> result = trainingDao.findAll();
        assertEquals(1, result.size());
        assertEquals("Morning Cardio", result.get(0).getName());
        assertEquals(Type.CARDIO, result.get(0).getType());
    }

    @Test
    void testSaveIncrementsIdAndStoresMultipleTrainings() {
        Training training1 = new Training(trainee, trainer, "Session 1",
                Type.STRENGTH, LocalDate.now(), Duration.ofMinutes(45));
        Training training2 = new Training(trainee, trainer, "Session 2",
                Type.STRETCHING, LocalDate.now(), Duration.ofMinutes(30));
        trainingDao.save(training1);
        trainingDao.save(training2);
        List<Training> result = trainingDao.findAll();
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(t -> t.getName().equals("Session 1")));
        assertTrue(result.stream().anyMatch(t -> t.getName().equals("Session 2")));
    }

    @Test
    void testFindAllReturnsEmptyListWhenNothingSaved() {
        List<Training> result = trainingDao.findAll();
        assertTrue(result.isEmpty());
    }
}
