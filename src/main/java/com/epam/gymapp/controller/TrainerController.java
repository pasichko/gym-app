package com.epam.gymapp.controller;

import com.epam.gymapp.dto.rest.NotAssignedTrainerDto;
import com.epam.gymapp.dto.rest.TrainerProfileRequestDto;
import com.epam.gymapp.dto.rest.TrainerProfileResponseDto;
import com.epam.gymapp.entity.Trainer;
import com.epam.gymapp.mapper.TrainerMapper;
import com.epam.gymapp.service.AuthService;
import com.epam.gymapp.service.TrainerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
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
@RequestMapping("api/v1/trainers")
@RequiredArgsConstructor
@Tag(name = "Trainer API", description = "Trainer Management")
public class TrainerController {
    private final AuthService authService;
    private final TrainerService trainerService;

    @Operation(
            summary = "Get trainer by username",
            description = "Retrieve trainer profile by their username",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Successfully retrieved trainer",
                            content = @Content(schema = @Schema(implementation = TrainerProfileResponseDto.class))),
                    @ApiResponse(responseCode = "403", description = "Access denied"),
                    @ApiResponse(responseCode = "404", description = "Trainer not found")
            }
    )
    @GetMapping("/{username}")
    public ResponseEntity<TrainerProfileResponseDto> getTrainer(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable("username") String username
    ) {
        if (!userDetails.getUsername().equals(username)) {
            log.warn("Access denied for user {} to GET /trainers/{}", userDetails.getUsername(), username);
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied");
        }

        log.info("GET /trainers/{} - Retrieving trainer profile", username);
        Trainer trainer = trainerService.selectByUsername(username);
        TrainerProfileResponseDto dto = TrainerMapper.toDto(trainer);
        log.info("Trainer {} found and mapped to DTO", username);
        return ResponseEntity.ok(dto);
    }

    @Operation(
            summary = "Get trainers not assigned to a specific trainee",
            description = "Retrieve trainers that are not assigned to a given trainee",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Successfully retrieved list of unassigned trainers",
                            content = @Content(array = @ArraySchema(schema = @Schema(implementation = NotAssignedTrainerDto.class)))),
                    @ApiResponse(responseCode = "403", description = "Access denied"),
                    @ApiResponse(responseCode = "404", description = "Trainee not found")
            }
    )
    @GetMapping("/not-assigned/{traineeUsername}")
    public ResponseEntity<List<NotAssignedTrainerDto>> getNotAssignedTrainer(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable("traineeUsername") String traineeUsername
    ) {
        log.info("GET /trainers/not-assigned/{} - Fetching unassigned trainers", traineeUsername);
        List<Trainer> notAssignedTrainers = trainerService.getNotAssignedTrainersByTraineeUsername(traineeUsername);
        List<NotAssignedTrainerDto> dtoList = TrainerMapper.toNotAssignedDto(notAssignedTrainers);
        log.info("Found {} unassigned trainers for trainee {}", dtoList.size(), traineeUsername);
        return ResponseEntity.ok(dtoList);
    }

    @Operation(
            summary = "Update trainer profile",
            description = "Update trainer details by username",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Trainer profile updated successfully",
                            content = @Content(schema = @Schema(implementation = TrainerProfileResponseDto.class))),
                    @ApiResponse(responseCode = "403", description = "Access denied"),
                    @ApiResponse(responseCode = "404", description = "Trainer not found")
            }
    )
    @PutMapping("/{username}")
    public ResponseEntity<TrainerProfileResponseDto> updateTrainer(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable("username") String username,
            @RequestBody TrainerProfileRequestDto dto
    ) {
        if (!userDetails.getUsername().equals(username)) {
            log.warn("Access denied for user {} to PUT /trainers/{}", userDetails.getUsername(), username);
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied");
        }

        log.info("PUT /trainers/{} - Updating trainer profile with data: {}", username, dto);
        Trainer trainer = trainerService.update(username, dto);
        TrainerProfileResponseDto response = TrainerMapper.toDto(trainer);
        log.info("Trainer {} updated successfully", username);
        return ResponseEntity.ok(response);
    }
}
