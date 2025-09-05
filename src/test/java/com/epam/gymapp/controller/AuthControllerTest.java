package com.epam.gymapp.controller;

import com.epam.gymapp.dto.rest.LoginDto;
import com.epam.gymapp.dto.rest.RegistrationTraineeRequestDto;
import com.epam.gymapp.dto.rest.RegistrationResponseDto;
import com.epam.gymapp.service.impl.AuthServiceImpl;
import com.epam.gymapp.service.TraineeService;
import com.epam.gymapp.service.TrainerService;
import com.epam.gymapp.util.JwtUtils;
import com.epam.gymapp.service.impl.JwtBlackListServiceImpl;
import com.epam.gymapp.service.impl.LoginAttemptServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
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

    @MockBean
    private JwtBlackListServiceImpl jwtBlackListServiceImpl;

    @MockBean
    private LoginAttemptServiceImpl loginAttemptServiceImpl;

    @MockBean
    private JwtUtils jwtUtils;

    @Test
    void loginSuccess_ReturnsToken() throws Exception {
        LoginDto loginDto = new LoginDto();
        loginDto.setUsername("Alice.Smith");
        loginDto.setPassword("a9F3kL2bR0");

        Mockito.when(authServiceImpl.authenticateUser(any(), any()))
                .thenReturn(Mockito.mock(org.springframework.security.core.Authentication.class));

        Mockito.when(jwtUtils.generateJwtToken(any()))
                .thenReturn("mocked-jwt-token");

        Mockito.when(loginAttemptServiceImpl.isBlocked(any())).thenReturn(false);

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("mocked-jwt-token"));
    }

    @Test
    void registerTrainee_ReturnsResponseDto() throws Exception {
        RegistrationTraineeRequestDto requestDto = new RegistrationTraineeRequestDto();
        requestDto.setFirstName("Alice");
        requestDto.setLastName("Smith");
        requestDto.setAddress("Some Address");

        RegistrationResponseDto responseDto = new RegistrationResponseDto("Alice.Smith", "plainPassword");

        Mockito.when(traineeService.create(any())).thenReturn(responseDto);

        mockMvc.perform(post("/api/v1/auth/registration/trainee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("Alice.Smith"))
                .andExpect(jsonPath("$.password").value("plainPassword"));
    }
}
