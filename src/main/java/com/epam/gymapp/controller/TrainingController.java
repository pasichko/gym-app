package com.epam.gymapp.controller;

import com.epam.gymapp.dto.TrainingDto;
import com.epam.gymapp.dto.rest.TraineeTrainingResponseDto;
import com.epam.gymapp.dto.rest.TrainerTrainingResponseDto;
import com.epam.gymapp.dto.rest.TrainingRequestDto;
import com.epam.gymapp.entity.Training;
import com.epam.gymapp.mapper.TrainingMapper;
import com.epam.gymapp.service.AuthService;
import com.epam.gymapp.service.TrainingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;

@Slf4j
@RestController
@RequestMapping("api/v1/trainings")
@RequiredArgsConstructor
@Tag(name = "Training API", description = "Training Management")
public class TrainingController {
    private final AuthService authService;
    private final TrainingService trainingService;

    @Operation(summary = "Get trainee training list by filters")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successfully retrieved training list",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = TraineeTrainingResponseDto.class))))
    })
    @GetMapping("/trainee")
    public ResponseEntity<List<TraineeTrainingResponseDto>> getTraineeTrainingListByCriteria(
            @RequestHeader("X-Username") String authUsername,
            @RequestHeader("X-Password") String authPassword,
            @Parameter(description = "Username of the trainee", required = true)
            @RequestParam("username") String username,
            @Parameter(description = "Training filter criteria")
            @ModelAttribute TrainingDto filter
    ) {
        authService.authenticate(authUsername, authPassword);

        log.info("GET /trainee - username={}, filter={}", username, filter);
        List<Training> trainings = trainingService.getTraineeTrainingListByUsernameAndCriteria(username, filter);
        List<TraineeTrainingResponseDto> dto = TrainingMapper.toTraineeDto(trainings);
        log.info("Returned {} trainee trainings", dto.size());
        return ResponseEntity.ok(dto);
    }

    @Operation(summary = "Get trainer training list by filters")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successfully retrieved training list",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = TrainerTrainingResponseDto.class))))
    })
    @GetMapping("/trainer")
    public ResponseEntity<List<TrainerTrainingResponseDto>> getTrainerTrainingListByCriteria(
            @RequestHeader("X-Username") String authUsername,
            @RequestHeader("X-Password") String authPassword,
            @Parameter(description = "Username of the trainer", required = true)
            @RequestParam("username") String username,
            @Parameter(description = "Training filter criteria")
            @ModelAttribute TrainingDto filter
    ) {
        authService.authenticate(authUsername, authPassword);

        log.info("GET /trainer - username={}, filter={}", username, filter);
        List<Training> trainings = trainingService.getTrainerTrainingListByUsernameAndCriteria(username, filter);
        List<TrainerTrainingResponseDto> dto = TrainingMapper.toTrainerDto(trainings);
        log.info("Returned {} trainer trainings", dto.size());
        return ResponseEntity.ok(dto);
    }

    @Operation(summary = "Create new training")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Training created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data")
    })
    @PostMapping
    public ResponseEntity<Void> create(
            @Parameter(description = "Training request body", required = true)
            @RequestBody TrainingRequestDto dto
    ) {
        log.info("POST /trainings - Creating training: {}", dto);
        trainingService.create(dto);
        log.info("Training successfully created");
        return ResponseEntity.ok().build();
    }
}
