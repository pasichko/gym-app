package com.epam.gymapp.controller;

import com.epam.gymapp.entity.Trainer;
import com.epam.gymapp.entity.TrainingType;
import com.epam.gymapp.entity.Type;
import com.epam.gymapp.service.AuthService;
import com.epam.gymapp.service.TrainerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TrainerController.class)
class TrainerControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TrainerService trainerService;

    @MockBean
    private AuthService authService;

    @Test
    void getTrainer_ShouldReturnTrainerProfile() throws Exception {
        Trainer trainer = new Trainer();
        trainer.setUsername("trainer1");
        trainer.setFirstName("Alice");
        trainer.setLastName("Smith");

        TrainingType specialization = new TrainingType();
        specialization.setId(1L);
        specialization.setName(Type.CARDIO);
        trainer.setSpecialization(specialization);
        trainer.setActive(true);

        when(trainerService.selectByUsername(anyString())).thenReturn(trainer);
        doNothing().when(authService).authenticate(anyString(), anyString());

        mockMvc.perform(get("/api/v1/trainers/trainer1")
                        .header("X-Username", "trainer")
                        .header("X-Password", "123")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Alice"))
                .andExpect(jsonPath("$.lastName").value("Smith"))
                .andExpect(jsonPath("$.specId").value(1))
                .andExpect(jsonPath("$.isActive").value(true));

        verify(trainerService, times(1)).selectByUsername("trainer1");
        verify(authService, times(1)).authenticate("trainer", "123");
    }

    @Test
    void getNotAssignedTrainer_ShouldReturnList() throws Exception {
        Trainer t1 = new Trainer();
        t1.setUsername("trainer1");
        TrainingType spec1 = new TrainingType();
        spec1.setId(1L);
        spec1.setName(Type.CARDIO);
        t1.setSpecialization(spec1);

        Trainer t2 = new Trainer();
        t2.setUsername("trainer2");
        TrainingType spec2 = new TrainingType();
        spec2.setId(2L);
        spec2.setName(Type.STRENGTH);
        t2.setSpecialization(spec2);

        when(trainerService.getNotAssignedTrainersByTraineeUsername(anyString()))
                .thenReturn(List.of(t1, t2));
        doNothing().when(authService).authenticate(anyString(), anyString());

        mockMvc.perform(get("/api/v1/trainers/not-assigned/trainee1")
                        .header("X-Username", "trainer")
                        .header("X-Password", "123")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].username").value("trainer1"))
                .andExpect(jsonPath("$[0].specId").value(1))
                .andExpect(jsonPath("$[1].username").value("trainer2"))
                .andExpect(jsonPath("$[1].specId").value(2));

        verify(trainerService, times(1)).getNotAssignedTrainersByTraineeUsername("trainee1");
        verify(authService, times(1)).authenticate("trainer", "123");
    }
}
