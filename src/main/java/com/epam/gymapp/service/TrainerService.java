package com.epam.gymapp.service;

import com.epam.gymapp.dto.rest.RegistrationTrainerRequestDto;
import com.epam.gymapp.dto.rest.TrainerProfileRequestDto;
import com.epam.gymapp.dto.rest.TrainerProfileResponseDto;
import com.epam.gymapp.entity.Trainer;

import java.util.List;

public interface TrainerService {
    Trainer create(RegistrationTrainerRequestDto dto);
    Trainer update(String username, TrainerProfileRequestDto dto);
    List<Trainer> selectAll();
    Trainer selectById(Long id);
    Trainer selectByUsername(String username);
    Trainer changePasswordByUsername(String username, String password);
    void deleteByUsername(String username);
    Trainer changeActiveByUsername(String username);
    List<Trainer> getNotAssignedTrainersByTraineeUsername(String username);
}
