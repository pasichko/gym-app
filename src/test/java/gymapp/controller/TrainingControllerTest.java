package gymapp.controller;

import com.epam.gymapp.controller.TrainingController;
import com.epam.gymapp.dto.TrainingDto;
import com.epam.gymapp.dto.rest.TraineeTrainingResponseDto;
import com.epam.gymapp.dto.rest.TrainerTrainingResponseDto;
import com.epam.gymapp.dto.rest.TrainingRequestDto;
import com.epam.gymapp.entity.Training;
import com.epam.gymapp.mapper.TrainingMapper;
import com.epam.gymapp.service.TrainingService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = TrainingController.class)
@ExtendWith(SpringExtension.class)
class TrainingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TrainingService trainingService;

    @Test
    void shouldReturnTraineeTrainingList() throws Exception {
        Training training = new Training();
        List<Training> trainings = Collections.singletonList(training);
        List<TraineeTrainingResponseDto> dtoList = TrainingMapper.toTraineeDto(trainings);

        when(trainingService.getTraineeTrainingListByUsernameAndCriteria(eq("john"), any(TrainingDto.class)))
                .thenReturn(trainings);

        mockMvc.perform(get("/api/v1/trainings/trainee")
                        .param("username", "john"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").exists());
    }

    @Test
    void shouldReturnTrainerTrainingList() throws Exception {
        Training training = new Training();
        List<Training> trainings = Collections.singletonList(training);
        List<TrainerTrainingResponseDto> dtoList = TrainingMapper.toTrainerDto(trainings);

        when(trainingService.getTrainerTrainingListByUsernameAndCriteria(eq("mark"), any(TrainingDto.class)))
                .thenReturn(trainings);

        mockMvc.perform(get("/api/v1/trainings/trainer")
                        .param("username", "mark"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").exists());
    }

    @Test
    void shouldCreateTraining() throws Exception {
        TrainingRequestDto requestDto = new TrainingRequestDto();
        requestDto.setName("Morning Session");

        doNothing().when(trainingService).create(any(TrainingRequestDto.class));

        mockMvc.perform(post("/api/v1/trainings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Morning Session\"}"))
                .andExpect(status().isOk());
    }
}