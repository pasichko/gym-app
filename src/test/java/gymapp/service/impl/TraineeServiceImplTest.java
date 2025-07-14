package gymapp.service.impl;

import com.epam.gymapp.dao.impl.TraineeDaoImpl;
import com.epam.gymapp.entity.Trainee;
import com.epam.gymapp.service.impl.TraineeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

class TraineeServiceImplTest {
    @Mock
    private TraineeDaoImpl traineeDao;
    private Map<String, Integer> usersWithSerialNumbers;

    @InjectMocks
    private TraineeServiceImpl traineeService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        usersWithSerialNumbers = new HashMap<>();
        traineeService.setUsersWithSerialNumbers(usersWithSerialNumbers);
    }

    @Test
    void testCreateNewUsername() {
        Trainee trainee = new Trainee("Ivan", "Petrov", true, LocalDate.of(2000, 1, 1), "Kyiv", 1L);
        trainee.setUsername("ivan");
        when(traineeDao.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        Trainee result = traineeService.create(trainee);
        assertEquals("ivan", result.getUsername());
        assertEquals(0, usersWithSerialNumbers.get("ivan"));
        verify(traineeDao).save(trainee);
    }

    @Test
    void testCreateDuplicateUsername() {
        usersWithSerialNumbers.put("ivan", 0);
        Trainee trainee = new Trainee("Ivan", "Petrov", true, LocalDate.of(2000, 1, 1), "Kyiv", 2L);
        trainee.setUsername("ivan");
        when(traineeDao.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        Trainee result = traineeService.create(trainee);
        assertEquals("ivan1", result.getUsername());
        assertEquals(1, usersWithSerialNumbers.get("ivan"));
        verify(traineeDao).save(trainee);
    }

    @Test
    void testUpdate() {
        Trainee trainee = new Trainee("Oleh", "Kozak", true, LocalDate.of(1999, 1, 1), "Lviv", 3L);
        when(traineeDao.update(3L, trainee)).thenReturn(trainee);
        Trainee result = traineeService.update(3L, trainee);
        assertEquals("Oleh", result.getFirstName());
        verify(traineeDao).update(3L, trainee);
    }

    @Test
    void testDelete() {
        traineeService.delete(5L);
        verify(traineeDao).delete(5L);
    }

    @Test
    void testSelectAll() {
        List<Trainee> mockList = List.of(
                new Trainee("A", "A", true, LocalDate.now(), "City", 1L),
                new Trainee("B", "B", true, LocalDate.now(), "City", 2L)
        );
        when(traineeDao.findAll()).thenReturn(mockList);
        List<Trainee> result = traineeService.selectAll();
        assertEquals(2, result.size());
        verify(traineeDao).findAll();
    }

    @Test
    void testSelectById() {
        Trainee trainee = new Trainee("Dmytro", "Borysov", true, LocalDate.now(), "Dnipro", 100L);
        when(traineeDao.findById(100L)).thenReturn(Optional.of(trainee));
        Optional<Trainee> result = traineeService.selectById(100L);
        assertTrue(result.isPresent());
        assertEquals("Dmytro", result.get().getFirstName());
        verify(traineeDao).findById(100L);
    }
}
