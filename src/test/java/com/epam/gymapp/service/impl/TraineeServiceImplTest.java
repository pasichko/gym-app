package com.epam.gymapp.service.impl;

import com.epam.gymapp.entity.Trainee;
import com.epam.gymapp.entity.Trainer;
import com.epam.gymapp.exception.UserNotFoundException;
import com.epam.gymapp.repo.TraineeRepository;
import com.epam.gymapp.repo.TrainerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TraineeServiceImplTest {

    @Mock
    private TraineeRepository traineeRepository;

    @Mock
    private TrainerRepository trainerRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private Map<String, Integer> usersWithSerialNumbers;

    @InjectMocks
    private TraineeServiceImpl traineeService;

    @BeforeEach
    void setUp() {
        usersWithSerialNumbers = new HashMap<>();
        traineeService = new TraineeServiceImpl(usersWithSerialNumbers, traineeRepository, trainerRepository, passwordEncoder);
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

        var result = traineeService.selectByUsername("johndoe");

        assertEquals("johndoe", result.getUsername());
    }

    @Test
    void testChangePasswordByUsername_Success() {
        Trainee trainee = new Trainee();
        trainee.setUsername("johndoe");
        when(traineeRepository.findByUsername("johndoe")).thenReturn(Optional.of(trainee));
        when(passwordEncoder.encode("newPass")).thenReturn("hashedNewPass");

        var updated = traineeService.changePasswordByUsername("johndoe", "newPass");

        assertEquals("hashedNewPass", updated.getPassword());
    }

    @Test
    void testUpdateTraineeTrainers_AllFound() {
        String traineeUsername = "johndoe";
        List<String> trainerUsernames = List.of("trainer1", "trainer2");

        Trainee trainee = new Trainee();
        trainee.setUsername(traineeUsername);

        List<Trainer> trainers = List.of(
                new Trainer() {{ setUsername("trainer1"); }},
                new Trainer() {{ setUsername("trainer2"); }}
        );

        when(traineeRepository.findByUsername(traineeUsername)).thenReturn(Optional.of(trainee));
        when(trainerRepository.findByUsernameIn(trainerUsernames)).thenReturn(trainers);

        var result = traineeService.updateTraineeTrainers(traineeUsername, trainerUsernames);

        assertEquals(2, result.size());
        assertEquals(Set.copyOf(trainers), trainee.getTrainers());
    }

    @Test
    void testUpdateTraineeTrainers_NotAllFound() {
        String traineeUsername = "johndoe";
        List<String> trainerUsernames = List.of("trainer1", "trainer2");

        Trainee trainee = new Trainee();
        trainee.setUsername(traineeUsername);

        List<Trainer> foundTrainers = List.of(new Trainer() {{ setUsername("trainer1"); }});

        when(traineeRepository.findByUsername(traineeUsername)).thenReturn(Optional.of(trainee));
        when(trainerRepository.findByUsernameIn(trainerUsernames)).thenReturn(foundTrainers);

        var ex = assertThrows(UserNotFoundException.class,
                () -> traineeService.updateTraineeTrainers(traineeUsername, trainerUsernames));

        assertTrue(ex.getMessage().contains("Trainers not found"));
    }
}
