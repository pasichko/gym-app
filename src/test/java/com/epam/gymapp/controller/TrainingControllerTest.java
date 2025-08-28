package com.epam.gymapp.controller;

import com.epam.gymapp.dto.TrainingDto;
import com.epam.gymapp.dto.rest.TrainingRequestDto;
import com.epam.gymapp.entity.*;
import com.epam.gymapp.service.TrainingService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TrainingController.class)
class TrainingControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TrainingService trainingService;

    @Test
    void getTraineeTrainingListByCriteria_ShouldReturnList() throws Exception {
        Training training = new Training();
        training.setName("Morning Workout");
        training.setDate(LocalDate.of(2025, 8, 28));
        training.setDuration(60);

        TrainingType type = new TrainingType(Type.STRENGTH);
        type.setId(1L);
        training.setTrainingType(type);

        Trainer trainer = new Trainer();
        trainer.setFirstName("Alice");
        trainer.setLastName("Smith");
        training.setTrainer(trainer);

        when(trainingService.getTraineeTrainingListByUsernameAndCriteria(
                eq("trainee1"), any(TrainingDto.class)))
                .thenReturn(List.of(training));

        mockMvc.perform(get("/api/v1/trainings/trainee")
                        .param("username", "trainee1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].trainingName").value("Morning Workout"))
                .andExpect(jsonPath("$[0].trainingDate").value("08.28.2025"))
                .andExpect(jsonPath("$[0].trainingType").value("STRENGTH"))
                .andExpect(jsonPath("$[0].trainingDuration").value(60))
                .andExpect(jsonPath("$[0].trainerName").value("Alice Smith"));

        verify(trainingService, times(1))
                .getTraineeTrainingListByUsernameAndCriteria(eq("trainee1"), any(TrainingDto.class));
    }

    @Test
    void createTraining_ShouldReturnOk() throws Exception {
        TrainingRequestDto dto = new TrainingRequestDto();
        dto.setTraineeUsername("trainee1");
        dto.setTrainerUsername("trainer1");
        dto.setName("Morning Workout");
        dto.setDate("2025-08-28");
        dto.setDuration(60);

        Training createdTraining = new Training();
        createdTraining.setName(dto.getName());
        createdTraining.setDate(LocalDate.parse(dto.getDate()));
        createdTraining.setDuration(dto.getDuration());

        when(trainingService.create(any(TrainingRequestDto.class)))
                .thenReturn(createdTraining);

        mockMvc.perform(post("/api/v1/trainings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());

        verify(trainingService, times(1)).create(any(TrainingRequestDto.class));
    }
}
