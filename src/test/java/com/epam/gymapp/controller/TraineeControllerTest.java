package com.epam.gymapp.controller;

import com.epam.gymapp.dto.rest.ActiveDto;
import com.epam.gymapp.dto.rest.TraineeProfileRequestDto;
import com.epam.gymapp.entity.Trainee;
import com.epam.gymapp.entity.Trainer;
import com.epam.gymapp.entity.TrainingType;
import com.epam.gymapp.entity.Type;
import com.epam.gymapp.service.AuthService;
import com.epam.gymapp.service.TraineeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TraineeController.class)
class TraineeControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TraineeService traineeService;

    @MockBean
    private AuthService authService;

    @Test
    void getTrainee_ShouldReturnTraineeProfile() throws Exception {
        Trainee trainee = new Trainee();
        trainee.setUsername("trainee1");

        when(traineeService.selectByUsername(anyString())).thenReturn(trainee);
        doNothing().when(authService).authenticate(anyString(), anyString());

        mockMvc.perform(get("/api/v1/trainees/trainee1")
                        .header("X-Username", "trainee")
                        .header("X-Password", "123")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("trainee1"));

        verify(traineeService, times(1)).selectByUsername("trainee1");
        verify(authService, times(1)).authenticate("trainee", "123");
    }

    @Test
    void updateTrainee_ShouldReturnUpdatedProfile() throws Exception {
        TraineeProfileRequestDto requestDto = new TraineeProfileRequestDto();
        requestDto.setFirstName("John");
        requestDto.setLastName("Doe");

        Trainee updatedTrainee = new Trainee();
        updatedTrainee.setUsername("trainee1");

        when(traineeService.update(anyString(), any(TraineeProfileRequestDto.class)))
                .thenReturn(updatedTrainee);
        doNothing().when(authService).authenticate(anyString(), anyString());

        mockMvc.perform(put("/api/v1/trainees/trainee1")
                        .header("X-Username", "trainee")
                        .header("X-Password", "123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("trainee1"));

        verify(traineeService, times(1)).update(anyString(), any(TraineeProfileRequestDto.class));
        verify(authService, times(1)).authenticate("trainee", "123");
    }

    @Test
    void changeActive_ShouldReturnOk() throws Exception {
        ActiveDto activeDto = new ActiveDto();
        activeDto.setIsActive(true);

        Trainee trainee = new Trainee();
        trainee.setUsername("trainee1");

        doNothing().when(authService).authenticate(anyString(), anyString());

        when(traineeService.changeActiveByUsername(anyString(), anyBoolean())).thenReturn(trainee);

        mockMvc.perform(patch("/api/v1/trainees/trainee1")
                        .header("X-Username", "trainee")
                        .header("X-Password", "123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(activeDto)))
                .andExpect(status().isOk());

        verify(traineeService, times(1)).changeActiveByUsername("trainee1", true);
        verify(authService, times(1)).authenticate("trainee", "123");
    }

    @Test
    void deleteTrainee_ShouldReturnOk() throws Exception {
        doNothing().when(authService).authenticate(anyString(), anyString());
        doNothing().when(traineeService).deleteByUsername(anyString());

        mockMvc.perform(delete("/api/v1/trainees/trainee1")
                        .header("X-Username", "trainee")
                        .header("X-Password", "123")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(traineeService, times(1)).deleteByUsername("trainee1");
        verify(authService, times(1)).authenticate("trainee", "123");
    }

    @Test
    void updateTraineeTrainers_ShouldReturnUpdatedList() throws Exception {
        List<String> trainerUsernames = List.of("trainer1", "trainer2");

        List<Trainer> updatedTrainers = trainerUsernames.stream().map(u -> {
            Trainer t = new Trainer();
            t.setUsername(u);

            TrainingType specialization = new TrainingType();
            specialization.setId(1L);
            specialization.setName(Type.CARDIO);
            t.setSpecialization(specialization);

            return t;
        }).toList();

        when(traineeService.updateTraineeTrainers(anyString(), anyList())).thenReturn(updatedTrainers);
        doNothing().when(authService).authenticate(anyString(), anyString());

        mockMvc.perform(put("/api/v1/trainees/trainee1/trainers")
                        .header("X-Username", "trainee")
                        .header("X-Password", "123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(trainerUsernames)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].username").value("trainer1"))
                .andExpect(jsonPath("$[1].username").value("trainer2"));

        verify(traineeService, times(1)).updateTraineeTrainers("trainee1", trainerUsernames);
        verify(authService, times(1)).authenticate("trainee", "123");
    }
}
