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
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TraineeControllerTest {
    private MockMvc mockMvc;

    private ObjectMapper objectMapper;

    @Mock
    private TraineeService traineeService;

    @InjectMocks
    private TraineeController traineeController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(traineeController).build();
        objectMapper = new ObjectMapper();
    }

    @Test
    @DisplayName("Should get trainee by username successfully")
    void shouldGetTraineeByUsername() throws Exception {
        // Given
        String username = "john.doe";
        Trainee trainee = new Trainee();
        trainee.setUsername(username);
        when(traineeService.selectByUsername(username)).thenReturn(trainee);

        // When & Then
        mockMvc.perform(get("/api/v1/trainees/{username}", username)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(username));
    }

    @Test
    @DisplayName("Should update trainee profile successfully")
    void shouldUpdateTraineeProfile() throws Exception {
        // Given
        String username = "john.doe";
        TraineeProfileRequestDto requestDto = new TraineeProfileRequestDto(
                "John",
                "Doe",
                "1995-05-15",
                "Kyiv, Ukraine",
                true
        );
        Trainee trainee = new Trainee();
        trainee.setUsername(username);
        when(traineeService.update(anyString(), any(TraineeProfileRequestDto.class))).thenReturn(trainee);

        String requestJson = objectMapper.writeValueAsString(requestDto);

        // When & Then
        mockMvc.perform(put("/api/v1/trainees/{username}", username)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(username));
    }



    @Test
    @DisplayName("Should delete trainee successfully")
    void shouldDeleteTrainee() throws Exception {
        // Given
        String username = "john.doe";

        doNothing().when(traineeService).deleteByUsername(username);

        // When & Then
        mockMvc.perform(delete("/api/v1/trainees/{username}", username)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }
}

