package gymapp.service.impl;

import com.epam.gymapp.entity.Trainee;
import com.epam.gymapp.entity.Trainer;
import com.epam.gymapp.exception.UserNotFoundException;
import com.epam.gymapp.repo.TraineeRepository;
import com.epam.gymapp.repo.TrainerRepository;
import com.epam.gymapp.service.impl.TraineeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.*;

import static org.junit.Assert.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TraineeServiceImplTest {

    @Mock
    private TraineeRepository traineeRepository;

    @Mock
    private TrainerRepository trainerRepository;

    private Map<String, Integer> usersWithSerialNumbers;

    private TraineeServiceImpl traineeService;

    @BeforeEach
    void setUp() {
        usersWithSerialNumbers = new HashMap<>();
        traineeService = new TraineeServiceImpl(usersWithSerialNumbers, traineeRepository, trainerRepository);
    }

    @Test
    void create_shouldAssignSerial_whenUsernameExists() {
        usersWithSerialNumbers.put("john", 1);
        Trainee trainee = new Trainee();
        trainee.setUsername("john");
        Trainee savedTrainee = new Trainee();
        savedTrainee.setUsername("john2");
        when(traineeRepository.save(any(Trainee.class))).thenReturn(savedTrainee);

        Trainee result = traineeService.create(trainee);

        assertEquals("john2", result.getUsername());
        assertEquals(2, usersWithSerialNumbers.get("john"));
        verify(traineeRepository).save(any(Trainee.class));
    }

    @Test
    void create_shouldRegisterNewUsername_whenUsernameNotExists() {
        Trainee trainee = new Trainee();
        trainee.setUsername("alice");
        when(traineeRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        Trainee result = traineeService.create(trainee);

        assertEquals("alice", result.getUsername());
        assertTrue(usersWithSerialNumbers.containsKey("alice"));
        assertEquals(0, usersWithSerialNumbers.get("alice"));
    }

    @Test
    void update_shouldThrow_whenUsernameAndPasswordNotMatch() {
        Trainee trainee = new Trainee();
        trainee.setUsername("user");
        trainee.setPassword("pass");

        when(traineeRepository.findByUsernameAndPassword("user", "pass"))
                .thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () ->
                traineeService.update(trainee));
    }

    @Test
    void update_shouldUpdateFields_whenUserFound() {
        Trainee existing = new Trainee();
        existing.setUsername("user");
        existing.setPassword("pass");
        existing.setAddress("Old Address");
        existing.setDateOfBirth(LocalDate.of(1980, 1, 1));

        Trainee update = new Trainee();
        update.setUsername("user");
        update.setPassword("pass");
        update.setAddress("Kyiv");
        update.setDateOfBirth(LocalDate.of(1990, 1, 1));

        when(traineeRepository.findByUsernameAndPassword("user", "pass"))
                .thenReturn(Optional.of(existing));

        Trainee result = traineeService.update(update);

        assertEquals("Kyiv", result.getAddress());
        assertEquals(LocalDate.of(1990, 1, 1), result.getDateOfBirth());
    }

    @Test
    void deleteById_shouldCallRepository() {
        traineeService.deleteById(1L);
        verify(traineeRepository).deleteById(1L);
    }

    @Test
    void deleteByUsername_shouldCallRepository() {
        traineeService.deleteByUsername("user");
        verify(traineeRepository).deleteByUsername("user");
    }

    @Test
    void selectAll_shouldReturnAllTrainees() {
        List<Trainee> list = List.of(new Trainee(), new Trainee());
        when(traineeRepository.findAll()).thenReturn(list);

        List<Trainee> result = traineeService.selectAll();

        assertEquals(2, result.size());
    }

    @Test
    void selectById_shouldReturnTrainee_whenExists() {
        Trainee trainee = new Trainee();
        when(traineeRepository.findById(1L)).thenReturn(Optional.of(trainee));

        Trainee result = traineeService.selectById(1L);

        assertEquals(trainee, result);
    }

    @Test
    void selectById_shouldThrow_whenNotFound() {
        when(traineeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () ->
                traineeService.selectById(1L));
    }

    @Test
    void selectByUsername_shouldReturnTrainee_whenExists() {
        Trainee trainee = new Trainee();
        when(traineeRepository.findByUsername("bob")).thenReturn(Optional.of(trainee));

        Trainee result = traineeService.selectByUsername("bob");

        assertEquals(trainee, result);
    }

    @Test
    void selectByUsername_shouldThrow_whenNotFound() {
        when(traineeRepository.findByUsername("bob")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () ->
                traineeService.selectByUsername("bob"));
    }

    @Test
    void changePasswordByUsername_shouldUpdatePassword() {
        Trainee trainee = new Trainee();
        trainee.setPassword("old");
        when(traineeRepository.findByUsername("bob")).thenReturn(Optional.of(trainee));

        Trainee result = traineeService.changePasswordByUsername("bob", "newpass");

        assertEquals("newpass", result.getPassword());
    }

    @Test
    void changeActiveByUsername_shouldToggleActiveStatus() {
        Trainee trainee = new Trainee();
        trainee.setActive(false);
        when(traineeRepository.findByUsername("bob")).thenReturn(Optional.of(trainee));

        Trainee result = traineeService.changeActiveByUsername("bob");

        assertTrue(result.isActive());
    }

    @Test
    void updateTraineeTrainers_shouldUpdateTrainers() {
        Trainee trainee = new Trainee();
        when(traineeRepository.findByUsername("user")).thenReturn(Optional.of(trainee));

        Trainer trainer1 = new Trainer();
        trainer1.setId(1L);
        Trainer trainer2 = new Trainer();
        trainer2.setId(2L);

        List<Long> ids = List.of(1L, 2L);
        when(trainerRepository.findAllById(ids)).thenReturn(List.of(trainer1, trainer2));

        traineeService.updateTraineeTrainers("user", ids);

        verify(traineeRepository).save(trainee);
        assertEquals(2, trainee.getTrainers().size());
    }
}
