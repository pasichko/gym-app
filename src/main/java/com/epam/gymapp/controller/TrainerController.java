package com.epam.gymapp.controller;

import com.epam.gymapp.dto.rest.NotAssignedTrainerDto;
import com.epam.gymapp.dto.rest.TrainerProfileRequestDto;
import com.epam.gymapp.dto.rest.TrainerProfileResponseDto;
import com.epam.gymapp.entity.Trainer;
import com.epam.gymapp.mapper.TrainerMapper;
import com.epam.gymapp.service.TrainerService;
import io.swagger.annotations.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("api/v1/trainers")
@RequiredArgsConstructor
@Api(value = "Trainer Management", tags = "Trainer API")
public class TrainerController {
    private final TrainerService trainerService;

    @ApiOperation(value = "Get trainer by username", response = TrainerProfileResponseDto.class)
    @ApiResponses({
            @ApiResponse(code = 200, message = "Successfully retrieved trainer"),
            @ApiResponse(code = 404, message = "Trainer not found")
    })
    @GetMapping("/{username}")
    public ResponseEntity<TrainerProfileResponseDto> getTrainer(
            @ApiParam(value = "Username of the trainer", required = true)
            @PathVariable("username") String username) {

        log.info("GET /trainers/{} - Retrieving trainer profile", username);

        Trainer trainer = trainerService.selectByUsername(username);
        TrainerProfileResponseDto dto = TrainerMapper.toDto(trainer);

        log.info("Trainer {} found and mapped to DTO", username);
        return ResponseEntity.ok().body(dto);
    }

    @ApiOperation(value = "Get trainers not assigned to a specific trainee", response = NotAssignedTrainerDto.class, responseContainer = "List")
    @ApiResponses({
            @ApiResponse(code = 200, message = "Successfully retrieved list of unassigned trainers"),
            @ApiResponse(code = 404, message = "Trainee not found")
    })
    @GetMapping("/not-assigned/{traineeUsername}")
    public ResponseEntity<List<NotAssignedTrainerDto>> getNotAssignedTrainer(
            @ApiParam(value = "Username of the trainee", required = true)
            @PathVariable("traineeUsername") String traineeUsername
    ) {
        log.info("GET /trainers/not-assigned/{} - Fetching unassigned trainers", traineeUsername);

        List<Trainer> notAssignedTrainers = trainerService.getNotAssignedTrainersByTraineeUsername(traineeUsername);
        List<NotAssignedTrainerDto> dtoList = TrainerMapper.toNotAssignedDto(notAssignedTrainers);

        log.info("Found {} unassigned trainers for trainee {}", dtoList.size(), traineeUsername);
        return ResponseEntity.ok().body(dtoList);
    }

    @ApiOperation(value = "Update trainer profile", response = TrainerProfileResponseDto.class)
    @ApiResponses({
            @ApiResponse(code = 200, message = "Trainer profile updated successfully"),
            @ApiResponse(code = 404, message = "Trainer not found")
    })
    @PutMapping("/{username}")
    public ResponseEntity<TrainerProfileResponseDto> updateTrainer(
            @ApiParam(value = "Username of the trainer", required = true)
            @PathVariable("username") String username,
            @ApiParam(value = "Updated trainer profile", required = true)
            @RequestBody TrainerProfileRequestDto dto
    ) {
        log.info("PUT /trainers/{} - Updating trainer profile with data: {}", username, dto);

        Trainer trainer = trainerService.update(username, dto);
        TrainerProfileResponseDto response = TrainerMapper.toDto(trainer);

        log.info("Trainer {} updated successfully", username);
        return ResponseEntity.ok(response);
    }

}
