package com.epam.gymapp.bdd.steps;

import com.epam.gymapp.dto.rest.TrainingRequestDto;
import com.epam.gymapp.entity.*;
import com.epam.gymapp.repo.TrainerRepository;
import com.epam.gymapp.service.impl.TraineeServiceImpl;
import com.epam.gymapp.service.impl.TrainerServiceImpl;
import com.epam.gymapp.service.impl.TrainingServiceImpl;
import com.epam.gymapp.util.JwtUtils;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import lombok.RequiredArgsConstructor;
import org.mockito.ArgumentCaptor;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@RequiredArgsConstructor
public class TrainingCreateOneSteps {
    private final MockMvc mockMvc;
    private final TrainingServiceImpl trainingService;
    private final TraineeServiceImpl traineeService;
    private final TrainerServiceImpl trainerService;
    private final UserDetailsService userDetailsService;
    private final JwtUtils jwtUtils;
    private final TrainerRepository trainerRepository;
    private String jwtToken;
    private ResultActions result;

    @Given("a traineeee with username {string} exists")
    public void aTraineeExists(String username) {
        Trainee trainee = new Trainee("Alice", "Smith", true, LocalDate.of(1995, 5, 15), "Kyiv");
        trainee.setUsername(username);

        when(traineeService.selectByUsername(username)).thenReturn(trainee);

        UserDetails userDetails = User.withUsername(username).password("password").authorities(List.of()).build();
        when(userDetailsService.loadUserByUsername(username)).thenReturn(userDetails);
    }

    @Given("a trainerrr with username {string} exists")
    public void aTrainerExists(String username) {
        Trainer trainer = new Trainer("Bob", "Johnson", true, new TrainingType(Type.STRENGTH));
        trainer.setUsername(username);

        when(trainerService.selectByUsername(username)).thenReturn(trainer);
        when(trainerRepository.findByUsername(username)).thenReturn(Optional.of(trainer));
    }

    @Given("I ammm authenticated as {string}")
    public void iAmAuthenticatedAs(String username) {
        this.jwtToken = "mock-jwt-token-for-" + username;

        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        when(jwtUtils.extractUsername(this.jwtToken)).thenReturn(username);
        when(jwtUtils.validateToken(this.jwtToken, userDetails)).thenReturn(true);
    }

    @When("I senddd a POST request to {string} with body:")
    public void iSendAPostRequest(String endpoint, String body) throws Exception {
        result = mockMvc.perform(post(endpoint)
                .header("Authorization", "Bearer " + this.jwtToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    @Then("theee response status should be {int}")
    public void theResponseStatusShouldBe(int status) throws Exception {
        result.andExpect(status().is(status));
    }

    @And("theee trainingService should create a training with trainee {string} and trainer {string}")
    public void trainingServiceShouldCreateTraining(String traineeUsername, String trainerUsername) {
        ArgumentCaptor<TrainingRequestDto> captor = ArgumentCaptor.forClass(TrainingRequestDto.class);
        verify(trainingService, times(1)).create(captor.capture());
        TrainingRequestDto dto = captor.getValue();
        assertEquals(traineeUsername, dto.getTraineeUsername());
        assertEquals(trainerUsername, dto.getTrainerUsername());
    }
}