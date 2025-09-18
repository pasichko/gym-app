package com.epam.gymapp.service.impl;

import com.epam.gymapp.dto.rest.RegistrationTrainerRequestDto;
import com.epam.gymapp.dto.rest.TrainerProfileRequestDto;
import com.epam.gymapp.entity.Trainer;
import com.epam.gymapp.entity.TrainingType;
import com.epam.gymapp.exception.UserNotFoundException;
import com.epam.gymapp.exception.SpecializationNotFoundException;
import com.epam.gymapp.repo.TrainerRepository;
import com.epam.gymapp.repo.TraineeRepository;
import com.epam.gymapp.repo.TrainingTypeRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrainerServiceImplTest {

    @Mock
    private TrainerRepository trainerRepository;
    @Mock
    private TraineeRepository traineeRepository;
    @Mock
    private TrainingTypeRepository trainingTypeRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private EntityManager entityManager;

    private Map<String, Integer> usersWithSerialNumbers;
    private TrainerServiceImpl trainerService;

    @BeforeEach
    void setUp() {
        usersWithSerialNumbers = new HashMap<>();
        trainerService = new TrainerServiceImpl(usersWithSerialNumbers, trainerRepository, traineeRepository, trainingTypeRepository, passwordEncoder);
        ReflectionTestUtils.setField(trainerService, "entityManager", entityManager);
    }

    @Test
    void testUpdate_UsernameChange() {
        String oldUsername = "john.doe";
        Trainer existing = new Trainer();
        existing.setUsername(oldUsername);
        existing.setFirstName("John");
        existing.setLastName("Doe");

        TrainerProfileRequestDto dto = new TrainerProfileRequestDto();
        dto.setFirstName("Jane");
        dto.setLastName("Smith");
        dto.setSpecId(1L);
        dto.setIsActive(true);

        TrainingType spec = new TrainingType();
        when(trainerRepository.findByUsername(oldUsername)).thenReturn(Optional.of(existing));
        when(trainingTypeRepository.findById(1L)).thenReturn(Optional.of(spec));

        var result = trainerService.update(oldUsername, dto);

        assertNotNull(result);
        assertEquals("Jane.Smith", result.getUsername());
        assertEquals("Jane", result.getFirstName());
        assertEquals("Smith", result.getLastName());
        assertTrue(result.isActive());
        assertEquals(spec, result.getSpecialization());
    }

    @Test
    void testSelectByUsername_Success() {
        Trainer trainer = new Trainer();
        trainer.setUsername("john.doe");
        when(trainerRepository.findByUsername("john.doe")).thenReturn(Optional.of(trainer));

        var result = trainerService.selectByUsername("john.doe");

        assertEquals("john.doe", result.getUsername());
    }

    @Test
    void testChangePasswordByUsername() {
        Trainer trainer = new Trainer();
        trainer.setUsername("john.doe");

        when(trainerRepository.findByUsername("john.doe")).thenReturn(Optional.of(trainer));
        when(passwordEncoder.encode("newpass")).thenReturn("hashedNewPass");

        var updated = trainerService.changePasswordByUsername("john.doe", "newpass");

        assertEquals("hashedNewPass", updated.getPassword());
    }

    @Test
    void testCreate_SpecializationNotFound() {
        RegistrationTrainerRequestDto dto = new RegistrationTrainerRequestDto();
        dto.setFirstName("John");
        dto.setLastName("Doe");
        dto.setSpecId(99L);

        when(trainingTypeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(SpecializationNotFoundException.class, () -> trainerService.create(dto));
    }

    @Test
    void testUpdate_TrainerNotFound() {
        TrainerProfileRequestDto dto = new TrainerProfileRequestDto();
        dto.setFirstName("Jane");
        dto.setLastName("Smith");
        dto.setSpecId(1L);
        dto.setIsActive(true);

        when(trainerRepository.findByUsername("ghost")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> trainerService.update("ghost", dto));
    }
}

