package gymapp.service.impl;

import com.epam.gymapp.entity.Trainer;
import com.epam.gymapp.entity.TrainingType;
import com.epam.gymapp.exception.UserNotFoundException;
import com.epam.gymapp.repo.TrainerRepository;
import com.epam.gymapp.service.impl.TrainerServiceImpl;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrainerServiceImplTest {

    @Mock
    private TrainerRepository trainerRepository;

    @Mock
    private EntityManager entityManager;

    private Map<String, Integer> usersWithSerialNumbers;

    private TrainerServiceImpl trainerService;

    @BeforeEach
    void setUp() {
        usersWithSerialNumbers = new HashMap<>();
        trainerService = new TrainerServiceImpl(trainerRepository, usersWithSerialNumbers);
        ReflectionTestUtils.setField(trainerService, "entityManager", entityManager);
    }

    @Test
    void create_shouldAssignSerial_whenUsernameExists() {
        usersWithSerialNumbers.put("mike", 2);
        Trainer trainer = new Trainer();
        trainer.setUsername("mike");
        Trainer saved = new Trainer();
        saved.setUsername("mike3");
        when(trainerRepository.save(any())).thenReturn(saved);
        Trainer result = trainerService.create(trainer);
        assertEquals("mike3", result.getUsername());
        assertEquals(3, usersWithSerialNumbers.get("mike"));
        verify(trainerRepository).save(any());
    }

    @Test
    void create_shouldRegisterNewUsername_whenUsernameNotExists() {
        Trainer trainer = new Trainer();
        trainer.setUsername("anna");
        when(trainerRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        Trainer result = trainerService.create(trainer);
        assertEquals("anna", result.getUsername());
        assertEquals(0, usersWithSerialNumbers.get("anna"));
        verify(trainerRepository).save(any());
    }

    @Test
    void update_shouldUpdateFields_whenTrainerExists() {
        Trainer existing = new Trainer();
        existing.setPassword("oldpass");
        existing.setActive(false);
        existing.setSpecialization(new TrainingType("oldSpec"));
        Trainer update = new Trainer();
        update.setPassword("newpass");
        update.setActive(true);
        update.setSpecialization(new TrainingType("newSpec"));
        when(trainerRepository.findById(1L)).thenReturn(Optional.of(existing));
        Trainer result = trainerService.update(1L, update);
        assertEquals("newpass", result.getPassword());
        assertTrue(result.isActive());
        assertEquals("newSpec", result.getSpecialization().getName());
    }

    @Test
    void update_shouldThrow_whenTrainerNotFound() {
        when(trainerRepository.findById(1L)).thenReturn(Optional.empty());
        Trainer trainer = new Trainer();
        assertThrows(EntityNotFoundException.class, () -> trainerService.update(1L, trainer));
    }

    @Test
    void selectAll_shouldReturnAllTrainers() {
        List<Trainer> trainers = List.of(new Trainer(), new Trainer());
        when(trainerRepository.findAll()).thenReturn(trainers);
        List<Trainer> result = trainerService.selectAll();
        assertEquals(2, result.size());
        verify(trainerRepository).findAll();
    }

    @Test
    void selectById_shouldReturnTrainer_whenExists() {
        Trainer trainer = new Trainer();
        when(trainerRepository.findById(1L)).thenReturn(Optional.of(trainer));
        Trainer result = trainerService.selectById(1L);
        assertEquals(trainer, result);
    }

    @Test
    void selectById_shouldThrow_whenNotFound() {
        when(trainerRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(UserNotFoundException.class, () -> trainerService.selectById(1L));
    }

    @Test
    void selectByUsername_shouldReturnTrainer_whenExists() {
        Trainer trainer = new Trainer();
        when(trainerRepository.findByUsername("bob")).thenReturn(Optional.of(trainer));
        Trainer result = trainerService.selectByUsername("bob");
        assertEquals(trainer, result);
    }

    @Test
    void selectByUsername_shouldThrow_whenNotFound() {
        when(trainerRepository.findByUsername("bob")).thenReturn(Optional.empty());
        assertThrows(UserNotFoundException.class, () -> trainerService.selectByUsername("bob"));
    }

    @Test
    void changePasswordByUsername_shouldChangePassword() {
        Trainer trainer = new Trainer();
        trainer.setPassword("old");
        when(trainerRepository.findByUsername("alice")).thenReturn(Optional.of(trainer));
        Trainer result = trainerService.changePasswordByUsername("alice", "newpass");
        assertEquals("newpass", result.getPassword());
    }

    @Test
    void deleteByUsername_shouldCallRepository() {
        doNothing().when(trainerRepository).deleteByUsername("charlie");
        trainerService.deleteByUsername("charlie");
        verify(trainerRepository).deleteByUsername("charlie");
    }

    @Test
    void changeActiveByUsername_shouldToggleActive() {
        Trainer trainer = new Trainer();
        trainer.setActive(false);
        when(trainerRepository.findByUsername("dave")).thenReturn(Optional.of(trainer));
        Trainer result = trainerService.changeActiveByUsername("dave");
        assertTrue(result.isActive());
    }


}
