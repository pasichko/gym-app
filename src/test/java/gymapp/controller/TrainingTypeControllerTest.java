package gymapp.controller;

import com.epam.gymapp.controller.TrainingTypeController;
import com.epam.gymapp.dto.rest.TrainingTypeDto;
import com.epam.gymapp.entity.TrainingType;
import com.epam.gymapp.entity.Type;
import com.epam.gymapp.service.TrainingTypeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

class TrainingTypeControllerTest {
    @Mock
    private TrainingTypeService trainingTypeService;

    @InjectMocks
    private TrainingTypeController trainingTypeController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetTrainingTypes() {
        TrainingType trainingType = new TrainingType();
        trainingType.setId(1L);
        trainingType.setName(Type.STRENGTH);
        List<TrainingType> trainingTypeList = List.of(trainingType);
        when(trainingTypeService.selectAllTrainingTypes()).thenReturn(trainingTypeList);
        ResponseEntity<List<TrainingTypeDto>> response = trainingTypeController.getTrainingTypes();
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        TrainingTypeDto dto = response.getBody().get(0);
        assertEquals(Type.STRENGTH.name(), dto.getTrainingType());
        verify(trainingTypeService, times(1)).selectAllTrainingTypes();
    }
}