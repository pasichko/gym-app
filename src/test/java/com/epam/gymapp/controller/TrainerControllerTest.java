package com.epam.gymapp.controller;

import com.epam.gymapp.entity.Trainer;
import com.epam.gymapp.entity.TrainingType;
import com.epam.gymapp.entity.Type;
import com.epam.gymapp.service.TrainerService;
import com.epam.gymapp.util.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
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
class TrainerControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TrainerService trainerService;

    @MockBean
    private UserDetailsService userDetailsService;

    @Autowired
    private JwtUtils jwtUtils;

    private String jwtToken;
    private final String username = "Bob.Johnson";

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
    void testGetTrainer() throws Exception {
        Trainer trainer = new Trainer();
        trainer.setUsername(username);
        trainer.setSpecialization(new TrainingType(Type.YOGA));

        when(trainerService.selectByUsername(username)).thenReturn(trainer);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/trainers/{username}", username)
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void testGetNotAssignedTrainer() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/trainers/not-assigned/{traineeUsername}", username)
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }
}