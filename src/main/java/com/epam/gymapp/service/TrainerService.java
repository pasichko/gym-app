package com.epam.gymapp.service;

import com.epam.gymapp.dto.rest.RegistrationResponseDto;
import com.epam.gymapp.dto.rest.RegistrationTrainerRequestDto;
import com.epam.gymapp.dto.rest.TrainerProfileRequestDto;
import com.epam.gymapp.dto.rest.TrainerProfileResponseDto;
import com.epam.gymapp.entity.Trainer;

import java.util.List;

public interface TrainerService {
    RegistrationResponseDto create(RegistrationTrainerRequestDto dto);
    Trainer update(String username, TrainerProfileRequestDto dto);
    Trainer selectByUsername(String username);
    Trainer changePasswordByUsername(String username, String password);
    List<Trainer> getNotAssignedTrainersByTraineeUsername(String username);
}
