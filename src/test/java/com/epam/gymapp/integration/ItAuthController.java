package com.epam.gymapp.integration;

import com.epam.gymapp.dto.rest.RegistrationTraineeRequestDto;
import com.epam.gymapp.entity.Trainee;
import com.epam.gymapp.repo.TraineeRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
@SpringBootTest
@ExtendWith(SpringExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ActiveProfiles("test")
@AutoConfigureMockMvc
public class ItAuthController {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private WebApplicationContext applicationContext;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TraineeRepository traineeRepository;

    private static final String TRAINER_USERNAME = "Bob.Johnson";

    @BeforeAll
    void init() {
        this.mockMvc = MockMvcBuilders
                .webAppContextSetup(applicationContext)
                .apply(springSecurity())
                .build();

        if (traineeRepository.findByUsername(TRAINER_USERNAME).isEmpty()) {
            Trainee trainee = new Trainee();
            trainee.setUsername(TRAINER_USERNAME);
            trainee.setFirstName("Bob");
            trainee.setLastName("Johnson");
            trainee.setDateOfBirth(LocalDate.of(2000, 1, 1));
            trainee.setAddress("Test Address");
            trainee.setPassword("password");
            traineeRepository.save(trainee);
        }
    }


    @Test
    void registerTrainee_success() throws Exception {
        RegistrationTraineeRequestDto dto = new RegistrationTraineeRequestDto(
                "John",
                "Doe",
                "03/03/2000",
                "Some Address"
        );

        mockMvc.perform(post("/api/v1/auth/registration/trainee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("John.Doe"))
                .andExpect(jsonPath("$.password").exists());
    }

    @Test
    void registerTrainee_fail_blankFirstName() throws Exception {
        RegistrationTraineeRequestDto dto = new RegistrationTraineeRequestDto(
                "",
                "Doe",
                "03/03/2000",
                "Some Address"
        );

        mockMvc.perform(post("/api/v1/auth/registration/trainee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }
}
