package com.epam.gymapp.controller;

import com.epam.gymapp.dto.rest.*;
import com.epam.gymapp.service.TraineeService;
import com.epam.gymapp.service.TrainerService;
import com.epam.gymapp.service.impl.AuthServiceImpl;
import com.epam.gymapp.service.impl.JwtBlackListServiceImpl;
import com.epam.gymapp.service.impl.LoginAttemptServiceImpl;
import com.epam.gymapp.util.JwtUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Authentication Controller")
public class AuthController {
    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final AuthServiceImpl authServiceImpl;
    private final JwtBlackListServiceImpl  jwtBlackListServiceImpl;
    private final LoginAttemptServiceImpl  loginAttemptServiceImpl;
    private final JwtUtils jwtUtils;

    @Operation(summary = "Login user", description = "Authenticate user with username and password")
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(
            @Parameter(description = "Login DTO", required = true) @RequestBody LoginDto dto) {

        String username = dto.getUsername();
        log.info("Attempting login for username: {}", username);

        if (loginAttemptServiceImpl.isBlocked(username)) {
            log.warn("Login attempt blocked for username: {}", username);
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(Map.of("error", "You are blocked, try it later"));
        }

        try {
            Authentication authentication = authServiceImpl.authenticateUser(username, dto.getPassword());
            loginAttemptServiceImpl.loginSucceeded(username);

            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String jwt = jwtUtils.generateJwtToken(userDetails);

            Map<String, String> response = new HashMap<>();
            response.put("token", jwt);

            log.info("Login successful for username: {}", username);
            return ResponseEntity.ok(response);
        } catch (AuthenticationException e) {
            log.warn("Login failed for username: {}", username);
            loginAttemptServiceImpl.loginFailed(username);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    @Operation(summary = "Register a new trainee")
    @PostMapping("/registration/trainee")
    public ResponseEntity<RegistrationResponseDto> registerTrainee(
            @Parameter(description = "Trainee registration DTO", required = true)
            @Valid @RequestBody RegistrationTraineeRequestDto dto) {
        RegistrationResponseDto responseDto = traineeService.create(dto);
        log.info("Registering new trainee: {}", responseDto.getUsername());
        log.info("Trainee {} registered successfully", responseDto.getUsername());
        return ResponseEntity.ok(responseDto);
    }

    @Operation(summary = "Register a new trainer")
    @PostMapping("/registration/trainer")
    public ResponseEntity<RegistrationResponseDto> registerTrainer(
            @Parameter(description = "Trainer registration DTO", required = true)
            @Valid @RequestBody RegistrationTrainerRequestDto dto) {
        RegistrationResponseDto responseDto = trainerService.create(dto);
        log.info("Registering new trainer: {}", responseDto.getUsername());
        log.info("Trainer {} registered successfully", responseDto.getUsername());
        return ResponseEntity.ok(responseDto);
    }

    @Operation(summary = "Change password for user")
    @PutMapping("/change-password")
    public ResponseEntity<Void> changePassword(
            @AuthenticationPrincipal UserDetails userDetails,
            @Parameter(description = "Change password DTO", required = true)
            @RequestBody ChangePasswordDto dto) {

        if (!userDetails.getUsername().equals(dto.getUsername())) {
            log.warn("Access denied: user {} tried to change password for {}",
                    userDetails.getUsername(), dto.getUsername());
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied");
        }

        log.info("Changing password for username: {}", userDetails.getUsername());
        authServiceImpl.changePassword(dto);
        log.info("Password changed successfully for username: {}", userDetails.getUsername());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader("Authorization") String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.badRequest().body("Missing or invalid Authorization header");
        }

        String token = authHeader.substring(7);
        Instant expiration = jwtUtils.getExpirationInstant(token);

        jwtBlackListServiceImpl.add(token, expiration);

        return ResponseEntity.ok("Logged out successfully");
    }
}
