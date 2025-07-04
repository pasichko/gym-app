package gymapp.dao.impl;

import com.epam.gymapp.dao.impl.TraineeDaoImpl;
import com.epam.gymapp.entity.Trainee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class TraineeDaoImplTest {
    private TraineeDaoImpl traineeDao;
    private Map<Long, Trainee> storage;

    @BeforeEach
    void setUp() {
        storage = new HashMap<>();
        traineeDao = new TraineeDaoImpl();
        traineeDao.setTraineeStorage(storage); // внедрение через сеттер
    }

    @Test
    void testSaveAndFindById() {
        Trainee trainee = new Trainee("John", "Doe", true, LocalDate.of(2000, 1, 1), "Kyiv", 1L);
        traineeDao.save(trainee);
        Optional<Trainee> result = traineeDao.findById(1L);
        assertTrue(result.isPresent());
        assertEquals("John", result.get().getFirstName());
    }

    @Test
    void testUpdateExistingTrainee() {
        Trainee trainee = new Trainee("John", "Doe", true, LocalDate.of(2000, 1, 1), "Kyiv", 1L);
        traineeDao.save(trainee);
        Trainee updated = new Trainee("Jack", "Smith", false, LocalDate.of(1999, 2, 2), "Lviv", 1L);
        Trainee result = traineeDao.update(1L, updated);
        assertEquals("Jack", result.getFirstName());
        assertFalse(result.isActive());
    }

    @Test
    void testUpdateNonExistingThrowsException() {
        Trainee trainee = new Trainee("Fake", "User", true, LocalDate.now(), "City", 99L);
        assertThrows(NoSuchElementException.class, () -> traineeDao.update(99L, trainee));
    }

    @Test
    void testDeleteExistingTrainee() {
        Trainee trainee = new Trainee("Delete", "Me", true, LocalDate.now(), "Nowhere", 2L);
        traineeDao.save(trainee);
        traineeDao.delete(2L);
        assertFalse(traineeDao.findById(2L).isPresent());
    }

    @Test
    void testDeleteNonExistingThrowsException() {
        assertThrows(NoSuchElementException.class, () -> traineeDao.delete(123L));
    }

    @Test
    void testFindAll() {
        traineeDao.save(new Trainee("A", "A", true, LocalDate.now(), "X", 1L));
        traineeDao.save(new Trainee("B", "B", true, LocalDate.now(), "Y", 2L));
        List<Trainee> all = traineeDao.findAll();
        assertEquals(2, all.size());
    }
}
