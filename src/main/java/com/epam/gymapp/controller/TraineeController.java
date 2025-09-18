package com.epam.gymapp.controller;

import com.epam.gymapp.dto.rest.*;
import com.epam.gymapp.entity.Trainee;
import com.epam.gymapp.entity.Trainer;
import com.epam.gymapp.mapper.TraineeMapper;
import com.epam.gymapp.mapper.TrainerMapper;
import com.epam.gymapp.service.TraineeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("api/v1/trainees")
@RequiredArgsConstructor
@Tag(name = "Trainee API", description = "Trainee Management")
public class TraineeController {
    private final TraineeService traineeService;

    @Operation(summary = "Get trainee by username")
    @GetMapping("/{username}")
    public ResponseEntity<TraineeProfileResponseDto> getTrainee(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable("username") String username
    ) {
        if (!userDetails.getUsername().equals(username)) {
            log.warn("Access denied for user {} to GET /trainees/{}", userDetails.getUsername(), username);
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied");
        }

        log.info("GET /trainees/{} - Retrieving trainee profile", username);
        Trainee trainee = traineeService.selectByUsername(username);
        TraineeProfileResponseDto dto = TraineeMapper.toDto(trainee);
        log.info("Trainee {} found and mapped to DTO", username);
        return ResponseEntity.ok(dto);
    }

    @Operation(summary = "Update trainee profile")
    @PutMapping("/{username}")
    public ResponseEntity<TraineeProfileResponseDto> updateTrainee(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable("username") String username,
            @RequestBody TraineeProfileRequestDto dto
    ) {
        if (!userDetails.getUsername().equals(username)) {
            log.warn("Access denied for user {} to PUT /trainees/{}", userDetails.getUsername(), username);
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied");
        }

        log.info("PUT /trainees/{} - Updating trainee with data: {}", username, dto);
        Trainee trainee = traineeService.update(username, dto);
        TraineeProfileResponseDto response = TraineeMapper.toDto(trainee);
        log.info("Trainee {} updated successfully", username);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Update trainee's trainers")
    @PutMapping("/{username}/trainers")
    public ResponseEntity<List<TraineeTrainersResponseDto>> updateTraineeTrainers(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable("username") String username,
            @RequestBody List<String> trainerUsernames
    ) {
        if (!userDetails.getUsername().equals(username)) {
            log.warn("Access denied for user {} to PUT /trainees/{}/trainers", userDetails.getUsername(), username);
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied");
        }

        log.info("PUT /trainees/{}/trainers - Updating trainers: {}", username, trainerUsernames);
        List<Trainer> updatedTrainers = traineeService.updateTraineeTrainers(username, trainerUsernames);
        List<TraineeTrainersResponseDto> response = updatedTrainers.stream()
                .map(TrainerMapper::toTraineeTrainersDto)
                .toList();
        log.info("Trainee {} trainers updated. Total assigned: {}", username, response.size());
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Change active status of a trainee")
    @PatchMapping("/{username}")
    public ResponseEntity<Void> changeActive(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable("username") String username,
            @RequestBody ActiveDto activeDto
    ) {
        if (!userDetails.getUsername().equals(username)) {
            log.warn("Access denied for user {} to PATCH /trainees/{}", userDetails.getUsername(), username);
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied");
        }

        log.info("PATCH /trainees/{} - Changing active status to {}", username, activeDto.getIsActive());
        traineeService.changeActiveByUsername(username, activeDto.getIsActive());
        log.info("Trainee {} active status updated", username);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Delete a trainee")
    @DeleteMapping("/{username}")
    public ResponseEntity<Void> deleteTrainee(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable("username") String username
    ) {
        if (!userDetails.getUsername().equals(username)) {
            log.warn("Access denied for user {} to DELETE /trainees/{}", userDetails.getUsername(), username);
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied");
        }

        log.info("DELETE /trainees/{} - Deleting trainee", username);
        traineeService.deleteByUsername(username);
        log.info("Trainee {} deleted successfully", username);
        return ResponseEntity.ok().build();
    }
}

