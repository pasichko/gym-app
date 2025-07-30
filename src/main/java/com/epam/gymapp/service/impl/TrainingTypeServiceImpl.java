package com.epam.gymapp.service.impl;

import com.epam.gymapp.entity.TrainingType;
import com.epam.gymapp.entity.Type;
import com.epam.gymapp.repo.TrainingTypeRepository;
import com.epam.gymapp.service.TrainingTypeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;

@Slf4j
@RequiredArgsConstructor
@Service
public class TrainingTypeServiceImpl implements TrainingTypeService {
    private final TrainingTypeRepository trainingTypeRepository;

    @Override
    public TrainingType selectByName(Type name) {
        log.info("Selecting training type by name: {}", name);
        return trainingTypeRepository.findByName(name)
                .orElseThrow(() -> {
                    log.error("Training type with name '{}' not found", name);
                    return new NoSuchElementException("Training type with name " + name + " not found");
                });
    }
}
