package com.epam.trainerworkload.service;

import com.epam.trainerworkload.dto.WorkloadRequest;
import com.epam.trainerworkload.document.TrainerWorkload;
import com.epam.trainerworkload.entity.Action;
import com.epam.trainerworkload.repo.TrainerWorkloadRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class WorkloadServiceTest {
    @Mock
    private TrainerWorkloadRepository repository;

    @InjectMocks
    private WorkloadService workloadService;

    private WorkloadRequest request;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        request = new WorkloadRequest();
        request.setTrainerUsername("john123");
        request.setTrainerFirstName("John");
        request.setTrainerLastName("Doe");
        request.setActive(true);
        request.setTrainingDate(LocalDate.of(2025, 10, 3));
        request.setTrainingDuration(60L);
        request.setActionType(Action.ADD);
    }


    @Test
    void shouldIncreaseDurationWhenMonthAlreadyExists() {
        TrainerWorkload existing = new TrainerWorkload();
        existing.setTrainerUsername("john123");
        TrainerWorkload.YearSummary ys = new TrainerWorkload.YearSummary();
        ys.setYear(2025);
        TrainerWorkload.MonthSummary ms = new TrainerWorkload.MonthSummary();
        ms.setMonth(10);
        ms.setTotalDuration(30L);
        ys.getMonths().add(ms);
        existing.getYears().add(ys);

        when(repository.findByTrainerUsername("john123")).thenReturn(Optional.of(existing));

        workloadService.updateWorkload(request);

        assertThat(ms.getTotalDuration()).isEqualTo(90L);
        verify(repository).save(existing);
    }

    @Test
    void shouldDecreaseDurationWhenActionIsDelete() {
        TrainerWorkload existing = new TrainerWorkload();
        existing.setTrainerUsername("john123");
        TrainerWorkload.YearSummary ys = new TrainerWorkload.YearSummary();
        ys.setYear(2025);
        TrainerWorkload.MonthSummary ms = new TrainerWorkload.MonthSummary();
        ms.setMonth(10);
        ms.setTotalDuration(100L);
        ys.getMonths().add(ms);
        existing.getYears().add(ys);

        when(repository.findByTrainerUsername("john123")).thenReturn(Optional.of(existing));

        request.setActionType(Action.DELETE);
        request.setTrainingDuration(40L);

        workloadService.updateWorkload(request);

        assertThat(ms.getTotalDuration()).isEqualTo(60L);
        verify(repository).save(existing);
    }

    @Test
    void shouldAddNewMonthIfNotExists() {
        TrainerWorkload existing = new TrainerWorkload();
        existing.setTrainerUsername("john123");
        TrainerWorkload.YearSummary ys = new TrainerWorkload.YearSummary();
        ys.setYear(2025);
        existing.getYears().add(ys);
        when(repository.findByTrainerUsername("john123")).thenReturn(Optional.of(existing));

        workloadService.updateWorkload(request);

        assertThat(ys.getMonths()).hasSize(1);
        assertThat(ys.getMonths().get(0).getMonth()).isEqualTo(10);
        verify(repository).save(existing);
    }

    @Test
    void shouldAddNewYearIfNotExists() {
        TrainerWorkload existing = new TrainerWorkload();
        existing.setTrainerUsername("john123");
        when(repository.findByTrainerUsername("john123")).thenReturn(Optional.of(existing));
        workloadService.updateWorkload(request);
        assertThat(existing.getYears()).hasSize(1);
        assertThat(existing.getYears().get(0).getYear()).isEqualTo(2025);
        verify(repository).save(existing);
    }
}