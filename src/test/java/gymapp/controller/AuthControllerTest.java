package gymapp.controller;

import com.epam.gymapp.controller.AuthController;
import com.epam.gymapp.dto.rest.ChangePasswordDto;
import com.epam.gymapp.dto.rest.LoginDto;
import com.epam.gymapp.dto.rest.RegistrationTraineeRequestDto;
import com.epam.gymapp.dto.rest.RegistrationTrainerRequestDto;
import com.epam.gymapp.entity.Trainee;
import com.epam.gymapp.entity.Trainer;
import com.epam.gymapp.service.TraineeService;
import com.epam.gymapp.service.TrainerService;
import com.epam.gymapp.service.impl.AuthServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AuthControllerTest {

    private MockMvc mockMvc;

    private ObjectMapper objectMapper;

    @Mock
    private TraineeService traineeService;

    @Mock
    private TrainerService trainerService;

    @Mock
    private AuthServiceImpl authServiceImpl;

    @InjectMocks
    private AuthController authController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(authController).build();
        objectMapper = new ObjectMapper();
    }

    @Test
    @DisplayName("Should login user successfully")
    void shouldLoginUser() throws Exception {
        // Given
        LoginDto dto = new LoginDto("user1", "password");
        String requestJson = objectMapper.writeValueAsString(dto);

        // When
        doNothing().when(authServiceImpl).loginUser(any(LoginDto.class));

        // Then
        mockMvc.perform(get("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Should register trainee successfully")
    void shouldRegisterTrainee() throws Exception {
        // Given
        RegistrationTraineeRequestDto dto = new RegistrationTraineeRequestDto(
                "John",
                "Doe",
                "1995-05-15",
                "Kyiv, Ukraine"
        );
        Trainee trainee = new Trainee();
        trainee.setUsername("john.doe");

        when(traineeService.create(any(RegistrationTraineeRequestDto.class))).thenReturn(trainee);

        String requestJson = objectMapper.writeValueAsString(dto);

        // When & Then
        mockMvc.perform(post("/api/v1/auth/registration/trainee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("john.doe"));
    }



    @Test
    @DisplayName("Should register trainer successfully")
    void shouldRegisterTrainer() throws Exception {
        // Given
        RegistrationTrainerRequestDto dto = new RegistrationTrainerRequestDto("Alex", "Strong", 1L);
        Trainer trainer = new Trainer();
        trainer.setUsername("alex.strong");

        when(trainerService.create(any(RegistrationTrainerRequestDto.class))).thenReturn(trainer);

        String requestJson = objectMapper.writeValueAsString(dto);

        // When & Then
        mockMvc.perform(post("/api/v1/auth/registration/trainer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("alex.strong"));
    }

    @Test
    @DisplayName("Should change password successfully")
    void shouldChangePassword() throws Exception {
        // Given
        ChangePasswordDto dto = new ChangePasswordDto("user1", "oldPass", "newPass");
        String requestJson = objectMapper.writeValueAsString(dto);

        // When
        doNothing().when(authServiceImpl).changePassword(any(ChangePasswordDto.class));

        // Then
        mockMvc.perform(put("/api/v1/auth/change-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk());
    }
}
