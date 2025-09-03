package com.epam.gymapp.controller;

import com.epam.gymapp.dto.rest.*;
import com.epam.gymapp.entity.Trainee;
import com.epam.gymapp.entity.Trainer;
import com.epam.gymapp.mapper.TraineeMapper;
import com.epam.gymapp.mapper.TrainerMapper;
import com.epam.gymapp.service.AuthService;
import com.epam.gymapp.service.TraineeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("api/v1/trainees")
@RequiredArgsConstructor
@Tag(name = "Trainee API", description = "Trainee Management")
public class TraineeController {
    private final TraineeService traineeService;
    private final AuthService authService;

    @Operation(summary = "Get trainee by username")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successfully retrieved trainee"),
            @ApiResponse(responseCode = "404", description = "Trainee not found")
    })
    @GetMapping("/{username}")
    public ResponseEntity<TraineeProfileResponseDto> getTrainee(
            @RequestHeader("X-Username") String authUsername,
            @RequestHeader("X-Password") String authPassword,
            @Parameter(description = "Username of the trainee", required = true)
            @PathVariable("username") String username
    ) {
        authService.authenticate(authUsername, authPassword);

        log.info("GET /trainees/{} - Retrieving trainee profile", username);
        Trainee trainee = traineeService.selectByUsername(username);
        TraineeProfileResponseDto dto = TraineeMapper.toDto(trainee);
        log.info("Trainee {} found and mapped to DTO", username);
        return ResponseEntity.ok(dto);
    }

    @Operation(summary = "Update trainee profile")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Trainee updated successfully"),
            @ApiResponse(responseCode = "404", description = "Trainee not found")
    })
    @PutMapping("/{username}")
    public ResponseEntity<TraineeProfileResponseDto> updateTrainee(
            @RequestHeader("X-Username") String authUsername,
            @RequestHeader("X-Password") String authPassword,
            @Parameter(description = "Username of the trainee", required = true)
            @PathVariable("username") String username,
            @Parameter(description = "Updated trainee profile", required = true)
            @RequestBody TraineeProfileRequestDto dto
    ) {
        authService.authenticate(authUsername, authPassword);

        log.info("PUT /trainees/{} - Updating trainee with data: {}", username, dto);
        Trainee trainee = traineeService.update(username, dto);
        TraineeProfileResponseDto response = TraineeMapper.toDto(trainee);
        log.info("Trainee {} updated successfully", username);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Update trainee's trainers")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Trainee trainers updated successfully"),
            @ApiResponse(responseCode = "404", description = "Trainee not found")
    })
    @PutMapping("/{username}/trainers")
    public ResponseEntity<List<TraineeTrainersResponseDto>> updateTraineeTrainers(
            @RequestHeader("X-Username") String authUsername,
            @RequestHeader("X-Password") String authPassword,
            @Parameter(description = "Username of the trainee", required = true)
            @PathVariable("username") String username,
            @Parameter(description = "List of trainer usernames to assign", required = true)
            @RequestBody List<String> trainerUsernames
    ) {
        authService.authenticate(authUsername, authPassword);

        log.info("PUT /trainees/{}/trainers - Updating trainers: {}", username, trainerUsernames);
        List<Trainer> updatedTrainers = traineeService.updateTraineeTrainers(username, trainerUsernames);
        List<TraineeTrainersResponseDto> response = updatedTrainers.stream()
                .map(TrainerMapper::toTraineeTrainersDto)
                .toList();
        log.info("Trainee {} trainers updated. Total assigned: {}", username, response.size());
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Change active status of a trainee")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Trainee active status changed"),
            @ApiResponse(responseCode = "404", description = "Trainee not found")
    })
    @PatchMapping("/{username}")
    public ResponseEntity<Void> changeActive(
            @RequestHeader("X-Username") String authUsername,
            @RequestHeader("X-Password") String authPassword,
            @Parameter(description = "Username of the trainee", required = true)
            @PathVariable("username") String username,
            @Parameter(description = "New active status", required = true)
            @RequestBody ActiveDto activeDto
    ) {
        authService.authenticate(authUsername, authPassword);

        log.info("PATCH /trainees/{} - Changing active status to {}", username, activeDto.getIsActive());
        traineeService.changeActiveByUsername(username, activeDto.getIsActive());
        log.info("Trainee {} active status updated", username);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Delete a trainee")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Trainee deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Trainee not found")
    })
    @DeleteMapping("/{username}")
    public ResponseEntity<Void> deleteTrainee(
            @RequestHeader("X-Username") String authUsername,
            @RequestHeader("X-Password") String authPassword,
            @Parameter(description = "Username of the trainee", required = true)
            @PathVariable("username") String username
    ) {
        authService.authenticate(authUsername, authPassword);

        log.info("DELETE /trainees/{} - Deleting trainee", username);
        traineeService.deleteByUsername(username);
        log.info("Trainee {} deleted successfully", username);
        return ResponseEntity.ok().build();
    }
}