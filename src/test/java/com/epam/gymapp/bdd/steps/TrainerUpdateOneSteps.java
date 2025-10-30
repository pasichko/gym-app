package com.epam.gymapp.bdd.steps;

import com.epam.gymapp.dto.rest.TrainerProfileRequestDto;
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
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@RequiredArgsConstructor
public class TrainerUpdateOneSteps {
    private final MockMvc mockMvc;
    private final TrainerServiceImpl trainerService;
    private final ObjectMapper objectMapper;
    private String currentUsername;
    private ResultActions result;

    @Given("a trainer with username {string} and first namee {string} exists")
    public void aTrainerExists(String username, String firstName) {
        Trainer existingTrainer = new Trainer();
        existingTrainer.setUsername(username);
        existingTrainer.setFirstName(firstName);
    }

    @Given("I am authenticated as the trainerr {string}")
    public void iAmAuthenticatedAsTrainer(String username) {
        this.currentUsername = username;
    }

    @Given("no trainer with username {string} existss")
    public void noTrainerExists(String username) {
        when(trainerService.update(eq(username), any(TrainerProfileRequestDto.class)))
                .thenThrow(new RuntimeException("Trainer not found"));
    }

    @When("I send a PUT request to {string} with the following bodyy:")
    public void iSendAPutRequest(String endpoint, String requestBody) throws Exception {
        TrainerProfileRequestDto requestDto = objectMapper.readValue(requestBody, TrainerProfileRequestDto.class);

        Trainer updatedTrainer = new Trainer();
        updatedTrainer.setUsername(extractUsernameFromEndpoint(endpoint));
        updatedTrainer.setFirstName(requestDto.getFirstName());
        updatedTrainer.setLastName(requestDto.getLastName());

        if (requestDto.getIsActive() != null) {
            updatedTrainer.setActive(requestDto.getIsActive());
        }

        if (requestDto.getSpecId() != null) {
            TrainingType mockSpecialization = new TrainingType();
            mockSpecialization.setId(requestDto.getSpecId());
            mockSpecialization.setName(Type.CARDIO);
            updatedTrainer.setSpecialization(mockSpecialization);
        }

        when(trainerService.update(eq(extractUsernameFromEndpoint(endpoint)), any(TrainerProfileRequestDto.class)))
                .thenReturn(updatedTrainer);

        Authentication auth = mockAuthentication(this.currentUsername);

        result = mockMvc.perform(
                put(endpoint)
                        .with(SecurityMockMvcRequestPostProcessors.authentication(auth))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
        );
    }

    @Then("the response status code should bee {int}")
    public void theResponseStatusCodeShouldBe(int statusCode) throws Exception {
        result.andExpect(status().is(statusCode));
    }

    @And("the response body should contain the updated first name {string} and last namee {string}")
    public void theResponseBodyShouldContainUpdatedName(String expectedFirstName, String expectedLastName) throws Exception {
        String jsonResponse = result.andReturn().getResponse().getContentAsString();
        TrainerProfileResponseDto responseDto = objectMapper.readValue(jsonResponse, TrainerProfileResponseDto.class);

        assertEquals(expectedFirstName, responseDto.getFirstName());
        assertEquals(expectedLastName, responseDto.getLastName());
    }

    private Authentication mockAuthentication(String username) {
        UserDetails userDetails = User.withUsername(username).password("password").authorities("ROLE_USER").build();
        return new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
    }

    private String extractUsernameFromEndpoint(String endpoint) {
        return endpoint.substring(endpoint.lastIndexOf('/') + 1);
    }
}