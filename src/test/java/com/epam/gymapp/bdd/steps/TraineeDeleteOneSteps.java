package com.epam.gymapp.bdd.steps;

import com.epam.gymapp.entity.Trainee;
import com.epam.gymapp.service.impl.TraineeServiceImpl;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;

@RequiredArgsConstructor
public class TraineeDeleteOneSteps {
    private final MockMvc mockMvc;
    private final TraineeServiceImpl traineeService;
    private String currentUsername;
    private ResultActions result;

    @Given("a trainee withh username {string} exists in the system")
    public void aTraineeExists(String username) {
        Trainee trainee = new Trainee(
                "Alice",
                "Smith",
                true,
                LocalDate.of(1995, 5, 15),
                "Kyiv"
        );
        trainee.setUsername(username);

        doNothing().when(traineeService).deleteByUsername(username);
    }

    @Given("I amm authenticated as {string}")
    public void iAmAuthenticatedAs(String username) {
        this.currentUsername = username;
    }

    @When("I send a DELETE request to {string}")
    public void iSendADeleteRequest(String endpoint) throws Exception {
        Authentication auth = mockAuthentication(currentUsername);

        result = mockMvc.perform(
                delete(endpoint)
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication(auth))
                        .contentType(MediaType.APPLICATION_JSON)
        );
    }

    @Then("thee response status should be {int}")
    public void theResponseStatusShouldBe(int statusCode) throws Exception {
        result.andExpect(status().is(statusCode));

        if (statusCode == 200) {
            verify(traineeService, times(1)).deleteByUsername(anyString());
        } else if (statusCode == 403) {
            verify(traineeService, never()).deleteByUsername(anyString());
        }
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