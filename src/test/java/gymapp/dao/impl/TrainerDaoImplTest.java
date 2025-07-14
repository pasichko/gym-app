package gymapp.dao.impl;

import com.epam.gymapp.dao.impl.TrainerDaoImpl;
import com.epam.gymapp.entity.Trainer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class TrainerDaoImplTest {
    private TrainerDaoImpl trainerDao;
    private Map<Long, Trainer> trainerStorage;

    @BeforeEach
    void setUp() {
        trainerStorage = new HashMap<>();
        trainerDao = new TrainerDaoImpl();
        trainerDao.setTrainerStorage(trainerStorage); // внедрение через сеттер
    }

    @Test
    void testSaveAndFindById() {
        Trainer trainer = new Trainer("Ivan", "Petrov", true, "Fitness", 1L);
        trainerDao.save(trainer);
        Optional<Trainer> result = trainerDao.findById(1L);
        assertTrue(result.isPresent());
        assertEquals("Ivan", result.get().getFirstName());
        assertEquals("Fitness", result.get().getSpecialization());
    }

    @Test
    void testUpdateExistingTrainer() {
        Trainer trainer = new Trainer("Ivan", "Petrov", true, "Fitness", 1L);
        trainerDao.save(trainer);
        Trainer updatedTrainer = new Trainer("Oleh", "Ivanov", false, "Boxing", 1L);
        Trainer result = trainerDao.update(1L, updatedTrainer);
        assertEquals("Oleh", result.getFirstName());
        assertFalse(result.isActive());
        assertEquals("Boxing", result.getSpecialization());
    }

    @Test
    void testUpdateNonExistingTrainerThrowsException() {
        Trainer trainer = new Trainer("Fake", "User", true, "None", 999L);
        assertThrows(NoSuchElementException.class, () -> trainerDao.update(999L, trainer));
    }

    @Test
    void testDeleteExistingTrainer() {
        Trainer trainer = new Trainer("Ivan", "Petrov", true, "Fitness", 1L);
        trainerDao.save(trainer);
        trainerDao.delete(1L);
        assertFalse(trainerDao.findById(1L).isPresent());
    }

    @Test
    void testDeleteNonExistingTrainerThrowsException() {
        assertThrows(NoSuchElementException.class, () -> trainerDao.delete(123L));
    }

    @Test
    void testFindAll() {
        trainerDao.save(new Trainer("A", "A", true, "SpecA", 1L));
        trainerDao.save(new Trainer("B", "B", true, "SpecB", 2L));
        List<Trainer> all = trainerDao.findAll();
        assertEquals(2, all.size());
    }
}
