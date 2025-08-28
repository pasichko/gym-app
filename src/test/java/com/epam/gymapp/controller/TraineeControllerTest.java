package com.epam.gymapp.controller;

import com.epam.gymapp.dto.rest.ActiveDto;
import com.epam.gymapp.dto.rest.TraineeProfileRequestDto;
import com.epam.gymapp.entity.Trainee;
import com.epam.gymapp.service.TraineeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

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

    @Test
    void getTrainee_ShouldReturnTraineeProfile() throws Exception {
        Trainee trainee = new Trainee();
        trainee.setUsername("trainee1");

        when(traineeService.selectByUsername(anyString())).thenReturn(trainee);

        mockMvc.perform(get("/api/v1/trainees/trainee1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("trainee1"));

        verify(traineeService, times(1)).selectByUsername("trainee1");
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

        mockMvc.perform(put("/api/v1/trainees/trainee1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("trainee1"));

        verify(traineeService, times(1)).update(anyString(), any(TraineeProfileRequestDto.class));
    }

    @Test
    void changeActive_ShouldReturnOk() throws Exception {
        ActiveDto activeDto = new ActiveDto();
        activeDto.setIsActive(true);

        Trainee trainee = new Trainee();
        trainee.setUsername("trainee1");

        when(traineeService.changeActiveByUsername(anyString(), anyBoolean()))
                .thenReturn(trainee);

        mockMvc.perform(patch("/api/v1/trainees/trainee1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(activeDto)))
                .andExpect(status().isOk());

        verify(traineeService, times(1)).changeActiveByUsername("trainee1", true);
    }

    @Test
    void deleteTrainee_ShouldReturnOk() throws Exception {
        doNothing().when(traineeService).deleteByUsername(anyString());

        mockMvc.perform(delete("/api/v1/trainees/trainee1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(traineeService, times(1)).deleteByUsername("trainee1");
    }
}
