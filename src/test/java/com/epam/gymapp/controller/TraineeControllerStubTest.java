package com.epam.gymapp.controller;

import com.epam.gymapp.dto.rest.ActiveDto;
import com.epam.gymapp.service.TraineeService;
import com.epam.gymapp.service.impl.TraineeServiceStubImpl;
import com.epam.gymapp.util.JwtUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TraineeControllerStubTest {
    @Autowired
    private MockMvc mockMvc;
    @MockBean
    private UserDetailsService userDetailsService;
    @Autowired
    private JwtUtils jwtUtils;
    @Autowired
    private TraineeService traineeService;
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
    void testChangeActive() throws Exception {
        ActiveDto activeDto = new ActiveDto(true);

        mockMvc.perform(MockMvcRequestBuilders.patch("/api/v1/trainees/{username}", username)
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(activeDto)))
                .andExpect(status().isOk());
    }

    @Test
    void testDeleteTrainee() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.delete("/api/v1/trainees/{username}", username)
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk());

        Assertions.assertThrows(RuntimeException.class, () -> traineeService.selectByUsername(username));
    }

    @TestConfiguration
    static class StubConfig {
        @Bean
        @Primary
        public TraineeService traineeServiceStub() {
            return new TraineeServiceStubImpl();
        }
    }
}