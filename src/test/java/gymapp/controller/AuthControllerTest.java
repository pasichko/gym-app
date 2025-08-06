package gymapp.controller;

import com.epam.gymapp.controller.AuthController;
import com.epam.gymapp.dto.rest.*;
import com.epam.gymapp.entity.Trainee;
import com.epam.gymapp.entity.Trainer;
import com.epam.gymapp.service.TraineeService;
import com.epam.gymapp.service.TrainerService;
import com.epam.gymapp.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthControllerTest {

    @Mock
    private AuthServiceImpl authServiceImpl;

    @Mock
    private TraineeService traineeService;

    @Mock
    private TrainerService trainerService;

    @InjectMocks
    private AuthController authController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testLogin_success() {
        LoginDto dto = new LoginDto();
        dto.setUsername("john");
        dto.setPassword("1234");

        doNothing().when(authServiceImpl).loginUser(dto);

        ResponseEntity<Void> response = authController.login(dto);

        assertEquals(200, response.getStatusCodeValue());
        verify(authServiceImpl, times(1)).loginUser(dto);
    }

    @Test
    void testRegisterTrainee_success() {
        RegistrationTraineeRequestDto dto = new RegistrationTraineeRequestDto();
        dto.setFirstName("John");
        dto.setLastName("Doe");
        dto.setAddress("Somewhere");

        Trainee trainee = new Trainee();
        trainee.setUsername("john.doe");

        when(traineeService.create(dto)).thenReturn(trainee);

        ResponseEntity<RegistrationResponseDto> response = authController.registerTrainee(dto);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("john.doe", response.getBody().getUsername());
    }

    @Test
    void testRegisterTrainer_success() {
        RegistrationTrainerRequestDto dto = new RegistrationTrainerRequestDto();
        dto.setFirstName("Jane");
        dto.setLastName("Smith");

        Trainer trainer = new Trainer();
        trainer.setUsername("jane.smith");

        when(trainerService.create(dto)).thenReturn(trainer);

        ResponseEntity<RegistrationResponseDto> response = authController.registerTrainer(dto);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("jane.smith", response.getBody().getUsername());
    }

    @Test
    void testChangePassword_success() {
        ChangePasswordDto dto = new ChangePasswordDto();
        dto.setUsername("john");
        dto.setOldPassword("oldPass");
        dto.setNewPassword("newPass");

        doNothing().when(authServiceImpl).changePassword(dto);

        ResponseEntity<Void> response = authController.changePassword(dto);

        assertEquals(200, response.getStatusCodeValue());
        verify(authServiceImpl).changePassword(dto);
    }
}