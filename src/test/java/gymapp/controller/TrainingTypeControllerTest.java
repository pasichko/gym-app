package gymapp.controller;

import com.epam.gymapp.controller.TrainingTypeController;
import com.epam.gymapp.dto.rest.TrainingTypeDto;
import com.epam.gymapp.entity.TrainingType;
import com.epam.gymapp.entity.Type;
import com.epam.gymapp.service.TrainingTypeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TrainingTypeControllerTest {

    private MockMvc mockMvc;

    private ObjectMapper objectMapper;

    @Mock
    private TrainingTypeService trainingTypeService;

    @InjectMocks
    private TrainingTypeController trainingTypeController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(trainingTypeController).build();
        objectMapper = new ObjectMapper();
    }

    @Test
    @DisplayName("Should get all training types successfully")
    void shouldGetAllTrainingTypes() throws Exception {
        // Given
        TrainingType trainingType1 = new TrainingType();
        trainingType1.setId(1L);
        trainingType1.setName(Type.CARDIO);

        TrainingType trainingType2 = new TrainingType();
        trainingType2.setId(2L);
        trainingType2.setName(Type.STRENGTH);

        when(trainingTypeService.selectAllTrainingTypes())
                .thenReturn(List.of(trainingType1, trainingType2));

        // When & Then
        mockMvc.perform(get("/api/v1/training-types")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Cardio"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].name").value("Strength"));
    }
}