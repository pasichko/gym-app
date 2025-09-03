package com.epam.gymapp.controller;

import com.epam.gymapp.dto.rest.TrainingTypeDto;
import com.epam.gymapp.mapper.TrainingTypeMapper;
import com.epam.gymapp.service.TrainingTypeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("api/v1/training-types")
@RequiredArgsConstructor
@Tag(name = "Training Type API", description = "Training Type Management")
public class TrainingTypeController {

    private final TrainingTypeService trainingTypeService;

    @Operation(summary = "Get all training types", description = "Returns a list of all available training types")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successfully retrieved training types",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = TrainingTypeDto.class))))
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
