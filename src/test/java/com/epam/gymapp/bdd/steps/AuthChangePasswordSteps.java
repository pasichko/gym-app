package com.epam.gymapp.bdd.steps;

import com.epam.gymapp.dto.rest.ChangePasswordDto;
import com.epam.gymapp.service.impl.AuthServiceImpl;
import com.epam.gymapp.util.JwtUtils;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lombok.RequiredArgsConstructor;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.ArrayList;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@RequiredArgsConstructor
public class AuthChangePasswordSteps {
    private final MockMvc mockMvc;
    private final AuthServiceImpl authServiceImpl;
    private final JwtUtils jwtUtils;
    private final UserDetailsService userDetailsService;
    private String jwtToken;
    private ResultActions resultActions;

    @Given("users with usernames {string} and {string} exist")
    public void usersExist(String username1, String username2) {
        UserDetails user1 = new User(username1, "password", new ArrayList<>());
        UserDetails user2 = new User(username2, "password", new ArrayList<>());
        when(userDetailsService.loadUserByUsername(username1)).thenReturn(user1);
        when(userDetailsService.loadUserByUsername(username2)).thenReturn(user2);
    }

    @Given("user {string} is authenticated")
    public void userIsAuthenticated(String username) {
        this.jwtToken = "mock-jwt-token-for-" + username;
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        when(jwtUtils.extractUsername(this.jwtToken)).thenReturn(username);
        when(jwtUtils.validateToken(this.jwtToken, userDetails)).thenReturn(true);
    }

    @When("a user sends a PUT request to {string} with the body:")
    public void userSendsPutRequest(String path, String requestBody) throws Exception {
        resultActions = mockMvc.perform(put(path)
                .header("Authorization", "Bearer " + this.jwtToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody));
    }

    @Then("the server should return status {int} {word}")
    public void serverShouldReturnStatus(int expectedStatus, String statusName) throws Exception {
        resultActions.andExpect(status().is(expectedStatus));
    }

    @And("the authServiceImpl should call the changePassword method with data for user {string}")
    public void authServiceShouldCallChangePassword(String username) throws Exception {
        ArgumentCaptor<ChangePasswordDto> captor = ArgumentCaptor.forClass(ChangePasswordDto.class);
        verify(authServiceImpl, times(1)).changePassword(captor.capture());
        ChangePasswordDto capturedDto = captor.getValue();
        assertThat(capturedDto.getUsername()).isEqualTo(username);
    }

    @And("the authServiceImpl should not call the changePassword method")
    public void authServiceShouldNotCallChangePassword() {
        verify(authServiceImpl, never()).changePassword(any(ChangePasswordDto.class));
    }
}