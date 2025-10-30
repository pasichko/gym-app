package com.epam.gymapp.controller;

import com.epam.gymapp.dto.rest.ActiveDto;
import com.epam.gymapp.dto.rest.TraineeProfileRequestDto;
import com.epam.gymapp.entity.Trainee;
import com.epam.gymapp.service.TraineeService;
import com.epam.gymapp.util.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TraineeControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TraineeService traineeService;

    @MockBean
    private UserDetailsService userDetailsService;

    @Autowired
    private JwtUtils jwtUtils;

    private String jwtToken;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String username = "Alice.Smith";

    @BeforeEach
    void setUp() {
        UserDetails userDetails = User.builder()
                .username(username)
                .password("password")
                .roles("USER")
                .build();
        when(userDetailsService.loadUserByUsername(username)).thenReturn(userDetails);

        jwtToken = jwtUtils.generateJwtToken(userDetails);
    }

    @Test
    void testGetTrainee() throws Exception {
        Trainee trainee = new Trainee();
        trainee.setUsername(username);

        when(traineeService.selectByUsername(username)).thenReturn(trainee);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/trainees/{username}", username)
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void testUpdateTrainee() throws Exception {
        TraineeProfileRequestDto requestDto = new TraineeProfileRequestDto();
        Trainee trainee = new Trainee();
        trainee.setUsername(username);

        when(traineeService.update(any(), any())).thenReturn(trainee);

        mockMvc.perform(MockMvcRequestBuilders.put("/api/v1/trainees/{username}", username)
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isOk());
    }

    @Test
    void testChangeActive() throws Exception {
        ActiveDto activeDto = new ActiveDto();
        activeDto.setIsActive(true);

        mockMvc.perform(MockMvcRequestBuilders.patch("/api/v1/trainees/{username}", username)
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(activeDto)))
                .andExpect(status().isOk());
    }

    @Test
    void testDeleteTrainee() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.delete("/api/v1/trainees/{username}", username)
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }
}