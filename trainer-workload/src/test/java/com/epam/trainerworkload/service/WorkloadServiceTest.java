package com.epam.trainerworkload.service;

import com.epam.trainerworkload.dto.WorkloadRequest;
import com.epam.trainerworkload.entity.TrainerWorkload;
import com.epam.trainerworkload.repo.InMemoryWorkloadRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.mockito.Mockito.*;

class WorkloadServiceTest {
    private InMemoryWorkloadRepository repository;
    private WorkloadService service;

    @BeforeEach
    void setUp() {
        repository = mock(InMemoryWorkloadRepository.class);
        service = new WorkloadService(repository);
    }

    @Test
    void updateWorkload_addNewTraining_shouldCreateNewWorkload() {
        WorkloadRequest request = new WorkloadRequest();
        request.setTrainerUsername("trainer1");
        request.setTrainerFirstName("John");
        request.setTrainerLastName("Doe");
        request.setActive(true);
        request.setTrainingDate(LocalDate.of(2025, 9, 29));
        request.setTrainingDuration(2);
        request.setActionType("ADD");

        when(repository.findByTrainerUsernameAndYearAndMonth("trainer1", 2025, 9))
                .thenReturn(Optional.empty());

        service.updateWorkload(request);

        verify(repository, times(1)).save(argThat(workload ->
                workload.getTrainerUsername().equals("trainer1") &&
                        workload.getYear() == 2025 &&
                        workload.getMonth() == 9 &&
                        workload.getTotalDuration() == 2
        ));
    }

    @Test
    void updateWorkload_addToExistingWorkload_shouldIncreaseDuration() {
        WorkloadRequest request = new WorkloadRequest();
        request.setTrainerUsername("trainer1");
        request.setTrainingDuration(3);
        request.setActionType("ADD");
        request.setTrainingDate(LocalDate.of(2025, 9, 29));

        TrainerWorkload existing = new TrainerWorkload("trainer1", "John", "Doe", true, 2025, 9, 5);

        when(repository.findByTrainerUsernameAndYearAndMonth("trainer1", 2025, 9))
                .thenReturn(Optional.of(existing));

        service.updateWorkload(request);

        verify(repository).save(argThat(workload -> workload.getTotalDuration() == 8));
    }

    @Test
    void updateWorkload_deleteFromExistingWorkload_shouldDecreaseDuration() {
        WorkloadRequest request = new WorkloadRequest();
        request.setTrainerUsername("trainer1");
        request.setTrainingDuration(2);
        request.setActionType("DELETE");
        request.setTrainingDate(LocalDate.of(2025, 9, 29));

        TrainerWorkload existing = new TrainerWorkload("trainer1", "John", "Doe", true, 2025, 9, 5);

        when(repository.findByTrainerUsernameAndYearAndMonth("trainer1", 2025, 9))
                .thenReturn(Optional.of(existing));

        service.updateWorkload(request);

        verify(repository).save(argThat(workload -> workload.getTotalDuration() == 3));
    }

    @Test
    void updateWorkload_deleteMoreThanExisting_shouldNotGoBelowZero() {
        WorkloadRequest request = new WorkloadRequest();
        request.setTrainerUsername("trainer1");
        request.setTrainingDuration(10);
        request.setActionType("DELETE");
        request.setTrainingDate(LocalDate.of(2025, 9, 29));

        TrainerWorkload existing = new TrainerWorkload("trainer1", "John", "Doe", true, 2025, 9, 5);

        when(repository.findByTrainerUsernameAndYearAndMonth("trainer1", 2025, 9))
                .thenReturn(Optional.of(existing));

        service.updateWorkload(request);

        verify(repository).save(argThat(workload -> workload.getTotalDuration() == 0));
    }
}