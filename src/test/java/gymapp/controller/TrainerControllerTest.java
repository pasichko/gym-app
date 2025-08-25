package gymapp.controller;


import com.epam.gymapp.controller.TrainerController;
import com.epam.gymapp.dto.rest.TrainerProfileRequestDto;
import com.epam.gymapp.entity.Trainer;
import com.epam.gymapp.service.TrainerService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TrainerControllerTest {

    private MockMvc mockMvc;

    private ObjectMapper objectMapper;

    @Mock
    private TrainerService trainerService;

    @InjectMocks
    private TrainerController trainerController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(trainerController).build();
        objectMapper = new ObjectMapper();
    }

    @Test
    @DisplayName("Should get trainer by username successfully")
    void shouldGetTrainerByUsername() throws Exception {
        // Given
        String username = "alex.strong";
        Trainer trainer = new Trainer();
        trainer.setUsername(username);
        when(trainerService.selectByUsername(username)).thenReturn(trainer);

        // When & Then
        mockMvc.perform(get("/api/v1/trainers/{username}", username)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(username));
    }

    @Test
    @DisplayName("Should get not assigned trainers for a trainee")
    void shouldGetNotAssignedTrainers() throws Exception {
        // Given
        String traineeUsername = "john.doe";

        Trainer trainer1 = new Trainer();
        trainer1.setUsername("trainer1");
        Trainer trainer2 = new Trainer();
        trainer2.setUsername("trainer2");

        when(trainerService.getNotAssignedTrainersByTraineeUsername(traineeUsername))
                .thenReturn(List.of(trainer1, trainer2));

        // When & Then
        mockMvc.perform(get("/api/v1/trainers/not-assigned/{traineeUsername}", traineeUsername)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].username").value("trainer1"))
                .andExpect(jsonPath("$[1].username").value("trainer2"));
    }

    @Test
    @DisplayName("Should update trainer profile successfully")
    void shouldUpdateTrainerProfile() throws Exception {
        // Given
        String username = "alex.strong";
        TrainerProfileRequestDto requestDto = new TrainerProfileRequestDto(
                "Alex",
                "Strong",
                1L,      // specId
                true     // isActive
        );

        Trainer trainer = new Trainer();
        trainer.setUsername(username);
        when(trainerService.update(anyString(), any(TrainerProfileRequestDto.class))).thenReturn(trainer);

        String requestJson = objectMapper.writeValueAsString(requestDto);

        // When & Then
        mockMvc.perform(put("/api/v1/trainers/{username}", username)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(username));
    }
}

