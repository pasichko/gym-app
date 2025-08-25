package com.epam.gymapp.controller;

import com.epam.gymapp.dto.rest.TrainingTypeDto;
import com.epam.gymapp.mapper.TrainingTypeMapper;
import com.epam.gymapp.service.TrainingTypeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.annotations.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("api/v1/training-types")
@RequiredArgsConstructor
@Api(value = "Training Type Management", tags = "Training Type API")
public class TrainingTypeController {

    private final TrainingTypeService trainingTypeService;

    @ApiOperation(
            value = "Get all training types",
            notes = "Returns a list of all available training types",
            response = TrainingTypeDto.class,
            responseContainer = "List"
    )
    @ApiResponses({
            @ApiResponse(code = 200, message = "Successfully retrieved training types")
    })
    @GetMapping
    public ResponseEntity<List<TrainingTypeDto>> getTrainingTypes() {
        log.info("Received GET request: /api/v1/training-types");

        List<TrainingTypeDto> trainingTypesDto = trainingTypeService
                .selectAllTrainingTypes()
                .stream()
                .map(TrainingTypeMapper::toDto)
                .toList();

        log.info("Returning {} training types", trainingTypesDto.size());

        return ResponseEntity.ok(trainingTypesDto);
    }
}