package gymapp.service.impl;

import com.epam.gymapp.dto.rest.RegistrationTraineeRequestDto;
import com.epam.gymapp.dto.rest.TraineeProfileRequestDto;
import com.epam.gymapp.entity.Trainee;
import com.epam.gymapp.entity.Trainer;
import com.epam.gymapp.exception.UserNotFoundException;
import com.epam.gymapp.repo.TraineeRepository;
import com.epam.gymapp.repo.TrainerRepository;
import com.epam.gymapp.service.impl.TraineeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.*;

import static org.junit.Assert.assertThrows;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TraineeServiceImplTest {
    @Mock
    private TraineeRepository traineeRepository;

    @Mock
    private TrainerRepository trainerRepository;

    @InjectMocks
    private TraineeServiceImpl traineeService;

    private final Map<String, Integer> usersWithSerialNumbers = new HashMap<>();

    @BeforeEach
    void setUp() {
        traineeService = new TraineeServiceImpl(usersWithSerialNumbers, traineeRepository, trainerRepository);
    }

    @Test
    void testCreate_NewUser() {
        RegistrationTraineeRequestDto dto = new RegistrationTraineeRequestDto();
        dto.setFirstName("John");
        dto.setLastName("Doe");
        dto.setAddress("Street 1");
        dto.setDateOfBirth("01/01/2000");
        when(traineeRepository.save(any(Trainee.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Trainee result = traineeService.create(dto);
        assertNotNull(result);
        assertEquals("John.Doe", result.getUsername());
        assertEquals("John", result.getFirstName());
        assertEquals("Doe", result.getLastName());
        assertEquals("Street 1", result.getAddress());
        assertNotNull(result.getPassword());
        assertEquals(LocalDate.of(2000, 1, 1), result.getDateOfBirth());
    }


    @Test
    void testUpdate_ExistingUser() {
        String username = "johndoe";
        Trainee existing = new Trainee();
        existing.setUsername(username);
        existing.setFirstName("John");
        existing.setLastName("Doe");
        TraineeProfileRequestDto dto = new TraineeProfileRequestDto();
        dto.setFirstName("Johnny");
        dto.setLastName("Doey");
        dto.setDateOfBirth("02/02/2001");
        dto.setAddress("Street 2");
        dto.setIsActive(true);
        when(traineeRepository.findByUsername(username)).thenReturn(Optional.of(existing));
        Trainee result = traineeService.update(username, dto);
        assertNotNull(result);
        assertEquals("Johnny.Doey", result.getUsername());
        assertEquals("Johnny", result.getFirstName());
        assertEquals("Doey", result.getLastName());
        assertEquals(LocalDate.of(2001, 2, 2), result.getDateOfBirth());
        assertEquals("Street 2", result.getAddress());
    }


    @Test
    void testDeleteByUsername_Success() {
        Trainee trainee = new Trainee();
        trainee.setUsername("johndoe");
        when(traineeRepository.findByUsername("johndoe")).thenReturn(Optional.of(trainee));
        traineeService.deleteByUsername("johndoe");
        verify(traineeRepository).delete(trainee);
    }

    @Test
    void testSelectByUsername_Found() {
        Trainee trainee = new Trainee();
        trainee.setUsername("johndoe");
        when(traineeRepository.findByUsername("johndoe")).thenReturn(Optional.of(trainee));
        Trainee result = traineeService.selectByUsername("johndoe");
        assertNotNull(result);
        assertEquals("johndoe", result.getUsername());
    }

    @Test
    void testChangePasswordByUsername_Success() {
        Trainee trainee = new Trainee();
        trainee.setUsername("johndoe");
        when(traineeRepository.findByUsername("johndoe")).thenReturn(Optional.of(trainee));
        Trainee updated = traineeService.changePasswordByUsername("johndoe", "newPass");
        assertEquals("newPass", updated.getPassword());
    }

    @Test
    void testUpdateTraineeTrainers_AllFound() {
        String traineeUsername = "johndoe";
        List<String> trainerUsernames = List.of("trainer1", "trainer2");
        Trainee trainee = new Trainee();
        trainee.setUsername(traineeUsername);
        List<Trainer> trainers = trainerUsernames.stream().map(username -> {
            Trainer t = new Trainer();
            t.setUsername(username);
            return t;
        }).toList();
        when(traineeRepository.findByUsername(traineeUsername)).thenReturn(Optional.of(trainee));
        when(trainerRepository.findByUsernameIn(trainerUsernames)).thenReturn(trainers);
        List<Trainer> result = traineeService.updateTraineeTrainers(traineeUsername, trainerUsernames);
        assertEquals(2, result.size());
        assertEquals(Set.copyOf(trainers), trainee.getTrainers());
    }

    @Test
    void testUpdateTraineeTrainers_NotAllFound() {
        String traineeUsername = "johndoe";
        List<String> trainerUsernames = List.of("trainer1", "trainer2");
        Trainee trainee = new Trainee();
        trainee.setUsername(traineeUsername);
        List<Trainer> foundTrainers = List.of(new Trainer() {{
            setUsername("trainer1");
        }});
        when(traineeRepository.findByUsername(traineeUsername)).thenReturn(Optional.of(trainee));
        when(trainerRepository.findByUsernameIn(trainerUsernames)).thenReturn(foundTrainers);

        UserNotFoundException ex = assertThrows(UserNotFoundException.class, () ->
                traineeService.updateTraineeTrainers(traineeUsername, trainerUsernames));
        assertTrue(ex.getMessage().contains("Trainers not found"));
    }
}
