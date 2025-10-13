package com.epam.gymapp.bdd.steps;

import com.epam.gymapp.dto.rest.TrainerProfileResponseDto;
import com.epam.gymapp.entity.Trainer;
import com.epam.gymapp.entity.TrainingType;
import com.epam.gymapp.entity.Type;
import com.epam.gymapp.service.impl.TrainerServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Assertions;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@RequiredArgsConstructor
public class TrainerGetOneSteps {
    private final MockMvc mockMvc;
    private final TrainerServiceImpl trainerService;
    private String currentUsername;
    private ResultActions result;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Given("a trainer withh username {string} exists in the system")
    public void aTrainerExists(String username) {
        Trainer trainer = new Trainer(
                "Bob",
                "Johnson",
                true,
                new TrainingType(Type.STRENGTH)
        );
        trainer.setUsername(username);

        when(trainerService.selectByUsername(username)).thenReturn(trainer);
    }

    @And("I am authenticatedd as {string}")
    public void iAmAuthenticatedAs(String username) {
        this.currentUsername = username;
    }

    @When("I send a GET requestt to {string}")
    public void iSendAGetRequest(String endpoint) throws Exception {
        Authentication auth = mockAuthentication(currentUsername);

        result = mockMvc.perform(
                get(endpoint)
                        .with(SecurityMockMvcRequestPostProcessors.authentication(auth))
                        .contentType(MediaType.APPLICATION_JSON)
        );
    }

    @Then("the response status shouldd be {int}")
    public void theResponseStatusShouldBe(int statusCode) throws Exception {
        result.andExpect(status().is(statusCode));
    }

    @Then("the response shouldd contain trainer first name {string} and last name {string}")
    public void theResponseShouldContainTrainerName(String expectedFirstName, String expectedLastName) throws Exception {
        String json = result.andReturn().getResponse().getContentAsString();

        TrainerProfileResponseDto response =
                objectMapper.readValue(json, TrainerProfileResponseDto.class);

        assertEquals(expectedFirstName, response.getFirstName());
        assertEquals(expectedLastName, response.getLastName());
    }

    @And("the response shouldd contain message {string}")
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