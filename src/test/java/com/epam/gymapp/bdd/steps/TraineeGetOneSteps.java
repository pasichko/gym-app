package com.epam.gymapp.bdd.steps;

import com.epam.gymapp.dto.rest.TraineeProfileResponseDto;
import com.epam.gymapp.entity.Trainee;
import com.epam.gymapp.service.impl.TraineeServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.cucumber.java.en.*;
import org.junit.jupiter.api.Assertions;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class TraineeGetOneSteps {
    private final MockMvc mockMvc;
    private final TraineeServiceImpl traineeService;
    private String currentUsername;
    private ResultActions result;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public TraineeGetOneSteps(MockMvc mockMvc, TraineeServiceImpl traineeService) {
        this.mockMvc = mockMvc;
        this.traineeService = traineeService;
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    @Given("a trainee with username {string} exists in the system")
    public void aTraineeExists(String username) {
        Trainee trainee = new Trainee(
                "Alice",
                "Smith",
                true,
                LocalDate.of(1995, 5, 15),
                "Kyiv"
        );
        trainee.setUsername(username);

        when(traineeService.selectByUsername(username)).thenReturn(trainee);
    }

    @And("I am authenticated as {string}")
    public void iAmAuthenticatedAs(String username) {
        this.currentUsername = username;
    }

    @When("I send a GET request to {string}")
    public void iSendAGetRequest(String endpoint) throws Exception {
        Authentication auth = mockAuthentication(currentUsername);

        result = mockMvc.perform(
                get(endpoint)
                        .with(SecurityMockMvcRequestPostProcessors.authentication(auth))
                        .contentType(MediaType.APPLICATION_JSON)
        );
    }

    @Then("the response status should be {int}")
    public void theResponseStatusShouldBe(int statusCode) throws Exception {
        result.andExpect(status().is(statusCode));
    }

    @Then("the response should contain trainee username {string}")
    public void theResponseShouldContainUsername(String expectedUsername) throws Exception {
        String json = result.andReturn().getResponse().getContentAsString();

        TraineeProfileResponseDto response =
                objectMapper.readValue(json, TraineeProfileResponseDto.class);

        assertEquals(expectedUsername, response.getUsername());
    }

    @And("the response should contain message {string}")
    public void theResponseShouldContainMessage(String message) throws Exception {
        String content = result.andReturn().getResponse().getContentAsString();
        Assertions.assertFalse(content.contains(message));
    }

    private Authentication mockAuthentication(String username) {
        UserDetails userDetails = User
                .withUsername(username)
                .password("password")
                .authorities(List.of())
                .build();

        return new UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities());
    }
}