package com.epam.gymapp.controller;

import com.epam.gymapp.dto.rest.*;
import com.epam.gymapp.entity.Trainee;
import com.epam.gymapp.entity.Trainer;
import com.epam.gymapp.mapper.TraineeMapper;
import com.epam.gymapp.mapper.TrainerMapper;
import com.epam.gymapp.service.TraineeService;
import com.epam.gymapp.service.TrainerService;
import com.epam.gymapp.service.impl.AuthServiceImpl;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@Slf4j
@RestController
@RequestMapping("api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Authentication Controller")
public class AuthController {

    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final AuthServiceImpl authServiceImpl;

    @Operation(summary = "Login user", description = "Authenticate user with username and password")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successfully logged in"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials")
    })
    @PostMapping("/login") // <-- лучше POST для логина, а не GET
    public ResponseEntity<Void> login(
            @Parameter(description = "Login DTO", required = true) @RequestBody LoginDto dto) {
        log.info("Attempting login for username: {}", dto.getUsername());
        authServiceImpl.loginUser(dto);
        log.info("Login successful for username: {}", dto.getUsername());
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Register a new trainee")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Trainee registered successfully")
    })
    @PostMapping("/registration/trainee")
    public ResponseEntity<RegistrationResponseDto> registerTrainee(
            @Parameter(description = "Trainee registration DTO", required = true)
            @RequestBody RegistrationTraineeRequestDto dto) {
        Trainee trainee = traineeService.create(dto);
        log.info("Registering new trainee: {}", trainee.getUsername());
        RegistrationResponseDto response = TraineeMapper.toResponseDto(trainee);
        log.info("Trainee {} registered successfully", trainee.getUsername());
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Register a new trainer")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Trainer registered successfully")
    })
    @PostMapping("/registration/trainer")
    public ResponseEntity<RegistrationResponseDto> registerTrainer(
            @Parameter(description = "Trainer registration DTO", required = true)
            @RequestBody RegistrationTrainerRequestDto dto) {
        Trainer trainer = trainerService.create(dto);
        log.info("Registering new trainer: {}", trainer.getUsername());
        RegistrationResponseDto response = TrainerMapper.toResponseDto(trainer);
        log.info("Trainer {} registered successfully", trainer.getUsername());
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Change password for user")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Password changed successfully")
    })
    @PutMapping("/change-password")
    public ResponseEntity<Void> changePassword(
            @Parameter(description = "Change password DTO", required = true)
            @RequestBody ChangePasswordDto dto) {
        log.info("Changing password for username: {}", dto.getUsername());
        authServiceImpl.changePassword(dto);
        log.info("Password changed successfully for username: {}", dto.getUsername());
        return ResponseEntity.ok().build();
    }
}
