package com.epam.gymapp.controller;

import com.epam.gymapp.dto.rest.*;
import com.epam.gymapp.entity.Trainee;
import com.epam.gymapp.entity.Trainer;
import com.epam.gymapp.mapper.TraineeMapper;
import com.epam.gymapp.mapper.TrainerMapper;
import com.epam.gymapp.service.TraineeService;
import io.swagger.annotations.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("api/v1/trainees")
@RequiredArgsConstructor
@Api(value = "Trainee Management", tags = "Trainee API")
public class TraineeController {
    private final TraineeService traineeService;

    @ApiOperation(value = "Get trainee by username", response = TraineeProfileResponseDto.class)
    @ApiResponses({
            @ApiResponse(code = 200, message = "Successfully retrieved trainee"),
            @ApiResponse(code = 404, message = "Trainee not found")
    })
    @GetMapping("/{username}")
    public ResponseEntity<TraineeProfileResponseDto> getTrainee(
            @ApiParam(value = "Username of the trainee", required = true)
            @PathVariable("username") String username
    ) {
        log.info("GET /trainees/{} - Retrieving trainee profile", username);
        Trainee trainee = traineeService.selectByUsername(username);
        TraineeProfileResponseDto dto = TraineeMapper.toDto(trainee);
        log.info("Trainee {} found and mapped to DTO", username);
        return ResponseEntity.ok(dto);
    }

    @ApiOperation(value = "Update trainee profile", response = TraineeProfileResponseDto.class)
    @PutMapping("/{username}")
    public ResponseEntity<TraineeProfileResponseDto> updateTrainee(
            @ApiParam(value = "Username of the trainee", required = true)
            @PathVariable("username") String username,
            @ApiParam(value = "Updated trainee profile", required = true)
            @RequestBody TraineeProfileRequestDto dto
    ) {
        log.info("PUT /trainees/{} - Updating trainee with data: {}", username, dto);
        Trainee trainee = traineeService.update(username, dto);
        TraineeProfileResponseDto response = TraineeMapper.toDto(trainee);
        log.info("Trainee {} updated successfully", username);
        return ResponseEntity.ok(response);
    }

    @ApiOperation(value = "Update trainee's trainers", response = TraineeTrainersResponseDto.class, responseContainer = "List")
    @PutMapping("/{username}/trainers")
    public ResponseEntity<List<TraineeTrainersResponseDto>> updateTraineeTrainers(
            @ApiParam(value = "Username of the trainee", required = true)
            @PathVariable("username") String username,
            @ApiParam(value = "List of trainer usernames to assign", required = true)
            @RequestBody List<String> trainerUsernames
    ) {
        log.info("PUT /trainees/{}/trainers - Updating trainers: {}", username, trainerUsernames);
        List<Trainer> updatedTrainers = traineeService.updateTraineeTrainers(username, trainerUsernames);
        List<TraineeTrainersResponseDto> response = updatedTrainers.stream()
                .map(TrainerMapper::toTraineeTrainersDto)
                .toList();
        log.info("Trainee {} trainers updated. Total assigned: {}", username, response.size());
        return ResponseEntity.ok(response);
    }

    @ApiOperation(value = "Change active status of a trainee")
    @PatchMapping("/{username}")
    public ResponseEntity<Void> changeActive(
            @ApiParam(value = "Username of the trainee", required = true)
            @PathVariable("username") String username,
            @ApiParam(value = "New active status", required = true)
            @RequestBody ActiveDto activeDto
    ) {
        log.info("PATCH /trainees/{} - Changing active status to {}", username, activeDto.getIsActive());
        traineeService.changeActiveByUsername(username, activeDto.getIsActive());
        log.info("Trainee {} active status updated", username);
        return ResponseEntity.ok().build();
    }

    @ApiOperation(value = "Delete a trainee")
    @DeleteMapping("/{username}")
    public ResponseEntity<Void> deleteTrainee(
            @ApiParam(value = "Username of the trainee", required = true)
            @PathVariable("username") String username
    ) {
        log.info("DELETE /trainees/{} - Deleting trainee", username);
        traineeService.deleteByUsername(username);
        log.info("Trainee {} deleted successfully", username);
        return ResponseEntity.ok().build();
    }

}
