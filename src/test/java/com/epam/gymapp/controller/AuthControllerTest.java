package com.epam.gymapp.controller;

import com.epam.gymapp.dto.rest.ChangePasswordDto;
import com.epam.gymapp.dto.rest.LoginDto;
import com.epam.gymapp.dto.rest.RegistrationTraineeRequestDto;
import com.epam.gymapp.dto.rest.RegistrationTrainerRequestDto;
import com.epam.gymapp.entity.Trainee;
import com.epam.gymapp.entity.Trainer;
import com.epam.gymapp.service.TraineeService;
import com.epam.gymapp.service.TrainerService;
import com.epam.gymapp.service.impl.AuthServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
class AuthControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TraineeService traineeService;

    @MockBean
    private TrainerService trainerService;

    @MockBean
    private AuthServiceImpl authServiceImpl;

    @Test
    void login_ShouldReturnOk() throws Exception {
        LoginDto dto = new LoginDto();
        dto.setUsername("user1");
        dto.setPassword("pass123");

        doNothing().when(authServiceImpl).loginUser(any(LoginDto.class));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());

        verify(authServiceImpl, times(1)).loginUser(any(LoginDto.class));
    }

    @Test
    void registerTrainee_ShouldReturnResponseDto() throws Exception {
        RegistrationTraineeRequestDto dto = new RegistrationTraineeRequestDto();
        dto.setFirstName("John");
        dto.setLastName("Doe");
        dto.setDateOfBirth("2000-01-01");
        dto.setAddress("123 Street");

        Trainee trainee = new Trainee();
        trainee.setUsername("traineeUser");

        when(traineeService.create(any(RegistrationTraineeRequestDto.class)))
                .thenReturn(trainee);

        mockMvc.perform(post("/api/v1/auth/registration/trainee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("traineeUser"));

        verify(traineeService, times(1)).create(any(RegistrationTraineeRequestDto.class));
    }

    @Test
    void registerTrainer_ShouldReturnResponseDto() throws Exception {
        RegistrationTrainerRequestDto dto = new RegistrationTrainerRequestDto();
        dto.setFirstName("Alice");
        dto.setLastName("Smith");
        dto.setSpecId(1L);

        Trainer trainer = new Trainer();
        trainer.setUsername("trainerUser");

        when(trainerService.create(any(RegistrationTrainerRequestDto.class)))
                .thenReturn(trainer);

        mockMvc.perform(post("/api/v1/auth/registration/trainer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("trainerUser"));

        verify(trainerService, times(1)).create(any(RegistrationTrainerRequestDto.class));
    }

    @Test
    void changePassword_ShouldReturnOk() throws Exception {
        ChangePasswordDto dto = new ChangePasswordDto();
        dto.setUsername("user1");
        dto.setOldPassword("oldPass");
        dto.setNewPassword("newPass");

        doNothing().when(authServiceImpl).changePassword(any(ChangePasswordDto.class));

        mockMvc.perform(put("/api/v1/auth/change-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());

        verify(authServiceImpl, times(1)).changePassword(any(ChangePasswordDto.class));
    }
}
