package com.epam.gymapp.integration;

import com.epam.gymapp.dto.rest.TrainingRequestDto;
import com.epam.gymapp.entity.Trainer;
import com.epam.gymapp.repo.TrainerRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;


@SpringBootTest
@ExtendWith(SpringExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ActiveProfiles("test")
@AutoConfigureMockMvc
public class ItTrainingControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private WebApplicationContext applicationContext;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TrainerRepository trainerRepository;

    private static final String TRAINEE_USERNAME = "Alice.Smith";
    private static final String TRAINER_USERNAME = "Bob.Johnson";

    @BeforeAll
    void init() {
        this.mockMvc = MockMvcBuilders
                .webAppContextSetup(applicationContext)
                .apply(springSecurity())
                .build();

        if (trainerRepository.findByUsername(TRAINER_USERNAME).isEmpty()) {
            Trainer trainer = new Trainer();
            trainer.setUsername(TRAINER_USERNAME);
            trainer.setFirstName("Best");
            trainer.setLastName("Trainer");
            trainerRepository.save(trainer);
        }
    }

    @Test
    @WithUserDetails(value = TRAINEE_USERNAME, userDetailsServiceBeanName = "myUserDetailsServiceImpl")
    void createTraining_success() throws Exception {
        TrainingRequestDto dto = new TrainingRequestDto(
                TRAINEE_USERNAME,
                TRAINER_USERNAME,
                "Java Basics",
                "10/20/2025",
                60
        );

        mockMvc.perform(post("/api/v1/trainings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto))
                        .header("Authorization", "Bearer dummy-token"))
                .andExpect(status().isOk());

    }

    @Test
    @WithUserDetails(value = TRAINEE_USERNAME, userDetailsServiceBeanName = "myUserDetailsServiceImpl")
    void createTraining_invalidData() throws Exception {
        TrainingRequestDto dto = new TrainingRequestDto(
                TRAINEE_USERNAME,
                TRAINER_USERNAME,
                "Java Basics",
                "2025-10-20",
                60
        );

        mockMvc.perform(post("/api/v1/trainings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto))
                        .header("Authorization", "Bearer dummy-token"))
                .andExpect(status().isBadRequest());
    }
}
