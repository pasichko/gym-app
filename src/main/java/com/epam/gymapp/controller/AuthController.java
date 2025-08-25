package com.epam.gymapp.controller;

import com.epam.gymapp.dto.rest.*;
import com.epam.gymapp.entity.Trainee;
import com.epam.gymapp.entity.Trainer;
import com.epam.gymapp.mapper.TraineeMapper;
import com.epam.gymapp.mapper.TrainerMapper;
import com.epam.gymapp.service.TraineeService;
import com.epam.gymapp.service.TrainerService;
import com.epam.gymapp.service.impl.AuthServiceImpl;
import io.swagger.annotations.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("api/v1/auth")
@RequiredArgsConstructor
@Api(value = "Authentication Controller", tags = {"Authentication"})
public class AuthController {
    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final AuthServiceImpl authServiceImpl;

    @ApiOperation(value = "Login user", notes = "Authenticate user with username and password")
    @ApiResponses({
            @ApiResponse(code = 200, message = "Successfully logged in"),
            @ApiResponse(code = 401, message = "Invalid credentials")
    })
    @GetMapping("/login")
    public ResponseEntity<Void> login(
            @ApiParam(value = "Login DTO", required = true) @RequestBody LoginDto dto) {
        log.info("Attempting login for username: {}", dto.getUsername());
        authServiceImpl.loginUser(dto);
        log.info("Login successful for username: {}", dto.getUsername());
        return ResponseEntity.ok().build();
    }

    @ApiOperation(value = "Register a new trainee")
    @ApiResponses({
            @ApiResponse(code = 200, message = "Trainee registered successfully")
    })
    @PostMapping("/registration/trainee")
    public ResponseEntity<RegistrationResponseDto> registerTrainee(
            @ApiParam(value = "Trainee registration DTO", required = true)
            @RequestBody RegistrationTraineeRequestDto dto) {
        Trainee trainee = traineeService.create(dto);
        log.info("Registering new trainee: {}", trainee.getUsername());
        RegistrationResponseDto response = TraineeMapper.toResponseDto(trainee);
        log.info("Trainee {} registered successfully", trainee.getUsername());
        return ResponseEntity.ok(response);
    }

    @ApiOperation(value = "Register a new trainer")
    @PostMapping("/registration/trainer")
    public ResponseEntity<RegistrationResponseDto> registerTrainer(
            @ApiParam(value = "Trainer registration DTO", required = true)
            @RequestBody RegistrationTrainerRequestDto dto) {
        Trainer trainer = trainerService.create(dto);
        log.info("Registering new trainer: {}", trainer.getUsername());
        RegistrationResponseDto response = TrainerMapper.toResponseDto(trainer);
        log.info("Trainer {} registered successfully", trainer.getUsername());
        return ResponseEntity.ok(response);
    }

    @ApiOperation(value = "Change password for user")
    @PutMapping("/change-password")
    public ResponseEntity<Void> changePassword(
            @ApiParam(value = "Change password DTO", required = true)
            @RequestBody ChangePasswordDto dto) {
        log.info("Changing password for username: {}", dto.getUsername());
        authServiceImpl.changePassword(dto);
        log.info("Password changed successfully for username: {}", dto.getUsername());
        return ResponseEntity.ok().build();
    }

}
