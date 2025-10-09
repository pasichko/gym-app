package com.epam.gymapp.bdd.auth.steps;

import com.epam.gymapp.exception.BadCredentialsException;
import com.epam.gymapp.service.impl.AuthServiceImpl;
import com.epam.gymapp.service.impl.LoginAttemptServiceImpl;
import com.epam.gymapp.util.JwtUtils;
import io.cucumber.java.en.Given;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;


import java.util.List;

import static org.mockito.Mockito.*;

public class AuthLoginSteps {

    private final AuthServiceImpl authServiceImpl;
    private final JwtUtils jwtUtils;
    private final LoginAttemptServiceImpl loginAttemptServiceImpl;

    public AuthLoginSteps(AuthServiceImpl authServiceImpl, JwtUtils jwtUtils, LoginAttemptServiceImpl loginAttemptServiceImpl) {
        this.authServiceImpl = authServiceImpl;
        this.jwtUtils = jwtUtils;
        this.loginAttemptServiceImpl = loginAttemptServiceImpl;
    }

    @Given("a user with username {string} and password {string} is registered")
    public void userIsRegistered(String username, String password) {
        when(authServiceImpl.authenticateUser(username, password))
                .thenReturn(mockAuthentication(username));
        when(jwtUtils.generateJwtToken(any())).thenReturn("jwt_value");
        when(loginAttemptServiceImpl.isBlocked(username)).thenReturn(false);
    }

    @Given("a user with username {string} is registered")
    public void userWithUsernameIsRegistered(String username) {
        when(authServiceImpl.authenticateUser(eq(username), any()))
                .thenThrow(new BadCredentialsException());
        when(loginAttemptServiceImpl.isBlocked(username)).thenReturn(false);
    }

    @Given("a user with username {string} is blocked")
    public void userWithUsernameIsBlocked(String username) {
        when(loginAttemptServiceImpl.isBlocked(username)).thenReturn(true);
    }

    private Authentication mockAuthentication(String username) {
        UserDetails userDetails = org.springframework.security.core.userdetails.User
                .withUsername(username)
                .password("password")
                .authorities(List.of())
                .build();

        return new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
    }
}
