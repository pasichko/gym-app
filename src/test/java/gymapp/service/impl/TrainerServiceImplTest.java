package gymapp.service.impl;

import com.epam.gymapp.dao.impl.TrainerDaoImpl;
import com.epam.gymapp.entity.Trainer;
import com.epam.gymapp.service.impl.TrainerServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

class TrainerServiceImplTest {
    @Mock
    private TrainerDaoImpl trainerDao;
    private Map<String, Integer> usersWithSerialNumbers;
    private TrainerServiceImpl trainerService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        usersWithSerialNumbers = new HashMap<>();
        trainerService = new TrainerServiceImpl();
        ReflectionTestUtils.setField(trainerService, "trainerDaoImpl", trainerDao);
        trainerService.setUsersWithSerialNumbers(usersWithSerialNumbers);
    }

    @Test
    void testCreateNewUsername() {
        Trainer trainer = new Trainer("Ivan", "Dmytrenko", true, "Strength", 1L);
        trainer.setUsername("ivan");
        when(trainerDao.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        Trainer result = trainerService.create(trainer);
        assertEquals("ivan", result.getUsername());
        assertEquals(0, usersWithSerialNumbers.get("ivan"));
        verify(trainerDao).save(trainer);
    }

    @Test
    void testCreateDuplicateUsername() {
        usersWithSerialNumbers.put("ivan", 0);
        Trainer trainer = new Trainer("Ivan", "Dmytrenko", true, "Strength", 2L);
        trainer.setUsername("ivan");
        when(trainerDao.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        Trainer result = trainerService.create(trainer);
        assertEquals("ivan1", result.getUsername());
        assertEquals(1, usersWithSerialNumbers.get("ivan"));
        verify(trainerDao).save(trainer);
    }

    @Test
    void testUpdate() {
        Trainer trainer = new Trainer("Olena", "Savchuk", true, "Yoga", 3L);
        when(trainerDao.update(3L, trainer)).thenReturn(trainer);
        Trainer result = trainerService.update(3L, trainer);
        assertEquals("Olena", result.getFirstName());
        verify(trainerDao).update(3L, trainer);
    }

    @Test
    void testSelectAll() {
        List<Trainer> list = List.of(
                new Trainer("A", "A", true, "SpecA", 1L),
                new Trainer("B", "B", true, "SpecB", 2L)
        );
        when(trainerDao.findAll()).thenReturn(list);
        List<Trainer> result = trainerService.selectAll();
        assertEquals(2, result.size());
        verify(trainerDao).findAll();
    }

    @Test
    void testSelectById() {
        Trainer trainer = new Trainer("Yurii", "Kolomiets", true, "Crossfit", 10L);
        when(trainerDao.findById(10L)).thenReturn(Optional.of(trainer));
        Optional<Trainer> result = trainerService.selectById(10L);
        assertTrue(result.isPresent());
        assertEquals("Yurii", result.get().getFirstName());
        verify(trainerDao).findById(10L);
    }
}
