package com.epam.gymapp.controller;

import com.epam.gymapp.dto.TrainingDto;
import com.epam.gymapp.dto.rest.TraineeTrainingResponseDto;
import com.epam.gymapp.dto.rest.TrainerTrainingResponseDto;
import com.epam.gymapp.dto.rest.TrainingRequestDto;
import com.epam.gymapp.entity.Training;
import com.epam.gymapp.mapper.TrainingMapper;
import com.epam.gymapp.service.TrainingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.annotations.*;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("api/v1/trainings")
@RequiredArgsConstructor
@Api(value = "Training Management", tags = "Training API")
public class TrainingController {

    private final TrainingService trainingService;

    @ApiOperation(
            value = "Get trainee training list by filters",
            response = TraineeTrainingResponseDto.class,
            responseContainer = "List"
    )
    @ApiResponses({
            @ApiResponse(code = 200, message = "Successfully retrieved training list")
    })
    @GetMapping("/trainee")
    public ResponseEntity<List<TraineeTrainingResponseDto>> getTraineeTrainingListByCriteria(
            @ApiParam(value = "Username of the trainee", required = true)
            @RequestParam("username") String username,

            @ApiParam(value = "Start date (MM.dd.yyyy)")
            @RequestParam(value = "from", required = false)
            @DateTimeFormat(pattern = "MM.dd.yyyy") LocalDate from,

            @ApiParam(value = "End date (MM.dd.yyyy)")
            @RequestParam(value = "to", required = false)
            @DateTimeFormat(pattern = "MM.dd.yyyy") LocalDate to,

            @ApiParam(value = "Trainer's full name (optional)")
            @RequestParam(value = "trainerName", required = false) String trainerName,

            @ApiParam(value = "Training type (optional)")
            @RequestParam(value = "trainingType", required = false) String trainingType
    ) {
        log.info("GET /trainee - username={}, from={}, to={}, trainerName={}, trainingType={}",
                username, from, to, trainerName, trainingType);

        TrainingDto filter = new TrainingDto(from, to, trainerName, null, trainingType);
        List<Training> trainings = trainingService.getTraineeTrainingListByUsernameAndCriteria(username, filter);
        List<TraineeTrainingResponseDto> dto = TrainingMapper.toTraineeDto(trainings);

        log.info("Returned {} trainee trainings", dto.size());
        return ResponseEntity.ok().body(dto);
    }

    @ApiOperation(
            value = "Get trainer training list by filters",
            response = TrainerTrainingResponseDto.class,
            responseContainer = "List"
    )
    @ApiResponses({
            @ApiResponse(code = 200, message = "Successfully retrieved training list")
    })
    @GetMapping("/trainer")
    public ResponseEntity<List<TrainerTrainingResponseDto>> getTrainerTrainingListByCriteria(
            @ApiParam(value = "Username of the trainer", required = true)
            @RequestParam("username") String username,

            @ApiParam(value = "Start date (MM.dd.yyyy)")
            @RequestParam(value = "from", required = false)
            @DateTimeFormat(pattern = "MM.dd.yyyy") LocalDate from,

            @ApiParam(value = "End date (MM.dd.yyyy)")
            @RequestParam(value = "to", required = false)
            @DateTimeFormat(pattern = "MM.dd.yyyy") LocalDate to,

            @ApiParam(value = "Trainee's full name (optional)")
            @RequestParam(value = "traineeName", required = false) String traineeName,

            @ApiParam(value = "Training type (optional)")
            @RequestParam(value = "trainingType", required = false) String trainingType
    ) {
        log.info("GET /trainer - username={}, from={}, to={}, traineeName={}, trainingType={}",
                username, from, to, traineeName, trainingType);

        TrainingDto filter = new TrainingDto(from, to, null, traineeName, trainingType);
        List<Training> trainings = trainingService.getTrainerTrainingListByUsernameAndCriteria(username, filter);
        List<TrainerTrainingResponseDto> dto = TrainingMapper.toTrainerDto(trainings);

        log.info("Returned {} trainer trainings", dto.size());
        return ResponseEntity.ok().body(dto);
    }

    @ApiOperation(value = "Create new training")
    @ApiResponses({
            @ApiResponse(code = 200, message = "Training created successfully"),
            @ApiResponse(code = 400, message = "Invalid request data")
    })
    @PostMapping
    public ResponseEntity<Void> create(
            @ApiParam(value = "Training request body", required = true)
            @RequestBody TrainingRequestDto dto) {

        log.info("POST /trainings - Creating training: {}", dto);
        trainingService.create(dto);
        log.info("Training successfully created");
        return ResponseEntity.ok().build();
    }
}
