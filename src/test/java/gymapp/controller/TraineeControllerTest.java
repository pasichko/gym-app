package gymapp.controller;

import com.epam.gymapp.controller.TraineeController;
import com.epam.gymapp.dto.rest.ActiveDto;
import com.epam.gymapp.dto.rest.TraineeProfileRequestDto;
import com.epam.gymapp.dto.rest.TraineeProfileResponseDto;
import com.epam.gymapp.dto.rest.TraineeTrainersResponseDto;
import com.epam.gymapp.entity.Trainee;
import com.epam.gymapp.entity.Trainer;
import com.epam.gymapp.entity.TrainingType;
import com.epam.gymapp.entity.Type;
import com.epam.gymapp.service.TraineeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TraineeControllerTest {
    @Mock
    private TraineeService traineeService;

    @InjectMocks
    private TraineeController traineeController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetTrainee_success() {
        String username = "john";
        Trainee trainee = new Trainee();
        trainee.setUsername(username);
        when(traineeService.selectByUsername(username)).thenReturn(trainee);
        ResponseEntity<TraineeProfileResponseDto> response = traineeController.getTrainee(username);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(username, response.getBody().getUsername());
    }

    @Test
    void testUpdateTrainee_success() {
        String username = "john";
        TraineeProfileRequestDto requestDto = new TraineeProfileRequestDto();
        requestDto.setFirstName("John");
        Trainee updatedTrainee = new Trainee();
        updatedTrainee.setUsername(username);
        when(traineeService.update(username, requestDto)).thenReturn(updatedTrainee);
        ResponseEntity<TraineeProfileResponseDto> response = traineeController.updateTrainee(username, requestDto);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(username, response.getBody().getUsername());
    }

    @Test
    void testUpdateTraineeTrainers_success() {
        String username = "john";
        List<String> trainerUsernames = List.of("trainer1", "trainer2");
        TrainingType spec1 = new TrainingType(); spec1.setId(1L); spec1.setName(Type.YOGA);
        TrainingType spec2 = new TrainingType(); spec2.setId(2L); spec2.setName(Type.STRENGTH);
        Trainer t1 = new Trainer();
        t1.setUsername("trainer1");
        t1.setSpecialization(spec1);
        Trainer t2 = new Trainer();
        t2.setUsername("trainer2");
        t2.setSpecialization(spec2);
        when(traineeService.updateTraineeTrainers(username, trainerUsernames)).thenReturn(List.of(t1, t2));
        ResponseEntity<List<TraineeTrainersResponseDto>> response =
                traineeController.updateTraineeTrainers(username, trainerUsernames);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(2, response.getBody().size());
        assertEquals("trainer1", response.getBody().get(0).getUsername());
        assertEquals("trainer2", response.getBody().get(1).getUsername());
    }

    @Test
    void testChangeActive_success() {
        String username = "john";
        ActiveDto activeDto = new ActiveDto();
        activeDto.setIsActive(true);
        ResponseEntity<Void> response = traineeController.changeActive(username, activeDto);
        assertEquals(200, response.getStatusCodeValue());
        verify(traineeService).changeActiveByUsername(username, true);
    }

    @Test
    void testDeleteTrainee_success() {
        String username = "john";
        doNothing().when(traineeService).deleteByUsername(username);
        ResponseEntity<Void> response = traineeController.deleteTrainee(username);
        assertEquals(200, response.getStatusCodeValue());
        verify(traineeService).deleteByUsername(username);
    }
}

