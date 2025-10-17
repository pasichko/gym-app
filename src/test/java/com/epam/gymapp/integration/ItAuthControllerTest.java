package com.epam.gymapp.integration;

import com.epam.gymapp.dto.rest.RegistrationTraineeRequestDto;
import com.epam.gymapp.entity.Trainee;
import com.epam.gymapp.repo.TraineeRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ActiveProfiles("test")
class ItAuthControllerTest {
    @LocalServerPort
    private int port;
    @Autowired
    private TestRestTemplate restTemplate;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private TraineeRepository traineeRepository;
    private static final String TRAINEE_USERNAME = "Bob.Johnson";
    private String baseUrl;

    @BeforeAll
    void init() {
        baseUrl = "http://localhost:" + port + "/api/v1/auth/registration/trainee";

        if (traineeRepository.findByUsername(TRAINEE_USERNAME).isEmpty()) {
            Trainee trainee = new Trainee();
            trainee.setUsername(TRAINEE_USERNAME);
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

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<RegistrationTraineeRequestDto> request = new HttpEntity<>(dto, headers);

        ResponseEntity<String> response = restTemplate.postForEntity(baseUrl, request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

        JsonNode json = objectMapper.readTree(response.getBody());
        assertThat(json.get("username").asText()).isEqualTo("John.Doe");
        assertThat(json.has("password")).isTrue();
    }
}