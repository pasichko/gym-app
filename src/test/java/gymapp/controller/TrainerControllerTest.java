package gymapp.controller;


import com.epam.gymapp.controller.TrainerController;
import com.epam.gymapp.dto.rest.NotAssignedTrainerDto;
import com.epam.gymapp.dto.rest.TrainerProfileRequestDto;
import com.epam.gymapp.dto.rest.TrainerProfileResponseDto;
import com.epam.gymapp.entity.Trainer;
import com.epam.gymapp.mapper.TrainerMapper;
import com.epam.gymapp.service.TrainerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TrainerControllerTest {
    @InjectMocks
    private TrainerController trainerController;

    @Mock
    private TrainerService trainerService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetTrainer_success() {
        String username = "trainer1";
        Trainer trainer = new Trainer();
        trainer.setUsername(username);
        TrainerProfileResponseDto dto = new TrainerProfileResponseDto();
        when(trainerService.selectByUsername(username)).thenReturn(trainer);
        try (MockedStatic<TrainerMapper> mockedStatic = mockStatic(TrainerMapper.class)) {
            mockedStatic.when(() -> TrainerMapper.toDto(trainer)).thenReturn(dto);
            ResponseEntity<TrainerProfileResponseDto> response = trainerController.getTrainer(username);
            assertEquals(200, response.getStatusCodeValue());
            assertEquals(dto, response.getBody());
        }
    }

    @Test
    void testGetNotAssignedTrainer_success() {
        String traineeUsername = "trainee1";
        Trainer t1 = new Trainer(); t1.setUsername("t1");
        Trainer t2 = new Trainer(); t2.setUsername("t2");
        List<Trainer> trainers = List.of(t1, t2);
        NotAssignedTrainerDto dto1 = new NotAssignedTrainerDto(); dto1.setUsername("t1");
        NotAssignedTrainerDto dto2 = new NotAssignedTrainerDto(); dto2.setUsername("t2");
        when(trainerService.getNotAssignedTrainersByTraineeUsername(traineeUsername)).thenReturn(trainers);
        try (MockedStatic<TrainerMapper> mockedStatic = mockStatic(TrainerMapper.class)) {
            mockedStatic.when(() -> TrainerMapper.toNotAssignedDto(trainers))
                    .thenReturn(List.of(dto1, dto2));
            ResponseEntity<List<NotAssignedTrainerDto>> response =
                    trainerController.getNotAssignedTrainer(traineeUsername);
            assertEquals(200, response.getStatusCodeValue());
            assertEquals(2, response.getBody().size());
            assertEquals("t1", response.getBody().get(0).getUsername());
        }
    }

    @Test
    void testUpdateTrainer_success() {
        String username = "trainer1";
        TrainerProfileRequestDto requestDto = new TrainerProfileRequestDto();
        requestDto.setFirstName("John");
        requestDto.setLastName("Doe");
        Trainer trainer = new Trainer();
        trainer.setUsername(username);
        TrainerProfileResponseDto responseDto = new TrainerProfileResponseDto();
        when(trainerService.update(username, requestDto)).thenReturn(trainer);
        try (MockedStatic<TrainerMapper> mockedStatic = mockStatic(TrainerMapper.class)) {
            mockedStatic.when(() -> TrainerMapper.toDto(trainer)).thenReturn(responseDto);

            ResponseEntity<TrainerProfileResponseDto> response =
                    trainerController.updateTrainer(username, requestDto);
            assertEquals(200, response.getStatusCodeValue());
            assertEquals(responseDto, response.getBody());
        }
    }
}
