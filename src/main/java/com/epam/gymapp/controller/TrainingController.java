package com.epam.gymapp.controller;

import com.epam.gymapp.dto.TrainingDto;
import com.epam.gymapp.dto.rest.TraineeTrainingResponseDto;
import com.epam.gymapp.dto.rest.TrainerTrainingResponseDto;
import com.epam.gymapp.dto.rest.TrainingRequestDto;
import com.epam.gymapp.entity.Training;
import com.epam.gymapp.mapper.TrainingMapper;
import com.epam.gymapp.service.TrainingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@RestController
@RequestMapping("api/v1/trainings")
@RequiredArgsConstructor
@Tag(name = "Training API", description = "Training Management")
public class TrainingController {
    private final TrainingService trainingService;

    @Operation(summary = "Get trainee training list by filters")
    @GetMapping("/trainee")
    public ResponseEntity<List<TraineeTrainingResponseDto>> getTraineeTrainingListByCriteria(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam("username") String username,
            @Valid @ModelAttribute TrainingDto filter
    ) {
        if (!userDetails.getUsername().equals(username)) {
            log.warn("Access denied for user {} to fetch trainings for {}", userDetails.getUsername(), username);
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied");
        }

        log.info("GET /trainee - user={}, username={}, filter={}", userDetails.getUsername(), username, filter);
        List<Training> trainings = trainingService.getTraineeTrainingListByUsernameAndCriteria(username, filter);
        List<TraineeTrainingResponseDto> dto = TrainingMapper.toTraineeDto(trainings);
        log.info("Returned {} trainee trainings for user {}", dto.size(), userDetails.getUsername());
        return ResponseEntity.ok(dto);
    }

    @Operation(summary = "Get trainer training list by filters")
    @GetMapping("/trainer")
    public ResponseEntity<List<TrainerTrainingResponseDto>> getTrainerTrainingListByCriteria(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam("username") String username,
            @Valid @ModelAttribute TrainingDto filter
    ) {
        if (!userDetails.getUsername().equals(username)) {
            log.warn("Access denied for user {} to fetch trainings for {}", userDetails.getUsername(), username);
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied");
        }

        log.info("GET /trainer - user={}, username={}, filter={}", userDetails.getUsername(), username, filter);
        List<Training> trainings = trainingService.getTrainerTrainingListByUsernameAndCriteria(username, filter);
        List<TrainerTrainingResponseDto> dto = TrainingMapper.toTrainerDto(trainings);
        log.info("Returned {} trainer trainings for user {}", dto.size(), userDetails.getUsername());
        return ResponseEntity.ok(dto);
    }

    @Operation(summary = "Create new training")
    @PostMapping
    public ResponseEntity<Void> createTraining(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody TrainingRequestDto dto
    ) {
        log.info("POST /trainings - user={}, creating training: {}", userDetails.getUsername(), dto);
        try {
            trainingService.create(dto);
            log.info("Training successfully created by user {}", userDetails.getUsername());
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            log.warn("Invalid training data submitted by user {}: {}", userDetails.getUsername(), dto, e);
            return ResponseEntity.badRequest().build();
        }
    }
}
