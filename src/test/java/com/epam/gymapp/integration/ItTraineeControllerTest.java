package com.epam.gymapp.integration;

import com.epam.gymapp.repo.TraineeRepository;
import com.epam.gymapp.repo.TrainerRepository;
import com.epam.gymapp.repo.TrainingTypeRepository;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.context.WebApplicationContext;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@SpringBootTest
@ExtendWith(SpringExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ActiveProfiles("test")
@AutoConfigureMockMvc
public class ItTraineeControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private WebApplicationContext applicationContext;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private TraineeRepository traineeRepository;
    @Autowired
    private TrainerRepository trainerRepository;
    @Autowired
    private TrainingTypeRepository trainingTypeRepository;
    @Autowired
    private TransactionTemplate transactionTemplate;

    private static final String TRAINEE_USERNAME = "Alice.Smith";
    private static final String ANOTHER_TRAINEE_USERNAME = "Diana.Miller";
    private static final String TRAINER_USERNAME = "Best.Trainer";
    private static final String USER_DETAILS_SERVICE_BEAN_NAME = "myUserDetailsServiceImpl";

    @BeforeAll
    public void init() {
        this.mockMvc = MockMvcBuilders
                .webAppContextSetup(applicationContext).apply(springSecurity())
                .build();
    }

    @Test
    @WithUserDetails(value = TRAINEE_USERNAME, userDetailsServiceBeanName = "myUserDetailsServiceImpl")
    void getTrainee() throws Exception {
        mockMvc.perform(get("/api/v1/trainees/{username}", TRAINEE_USERNAME))
                .andExpect(content().contentType("application/json"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username", is(TRAINEE_USERNAME)))
                .andDo(print());
    }

    @Test
    @WithUserDetails(value = TRAINEE_USERNAME, userDetailsServiceBeanName = "myUserDetailsServiceImpl")
    void getTraineeWithoutAccess() throws Exception {
        mockMvc.perform(get("/api/v1/trainees/{username}", ANOTHER_TRAINEE_USERNAME))
                .andExpect(status().isForbidden())
                .andDo(print());
    }
}