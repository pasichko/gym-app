package com.epam.trainerworkload.service;

import com.epam.trainerworkload.dto.WorkloadRequest;
import com.epam.trainerworkload.document.TrainerWorkload;
import com.epam.trainerworkload.entity.Action;
import com.epam.trainerworkload.repo.TrainerWorkloadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class WorkloadService {
    private final TrainerWorkloadRepository repository;

    @Transactional
    public void updateWorkload(WorkloadRequest request) {
        String username = request.getTrainerUsername();
        int year = request.getTrainingDate().getYear();
        int month = request.getTrainingDate().getMonthValue();
        long duration = (request.getTrainingDuration() != null) ? request.getTrainingDuration() : 0L;
        Action actionType = (request.getActionType() != null) ? request.getActionType() : Action.ADD;

        log.info("Transaction START: update workload for trainer={} actionType={} year={} month={} duration={}",
                username, actionType, year, month, duration);

        TrainerWorkload summary = repository.findByTrainerUsername(username)
                .orElseGet(() -> {
                    log.debug("Trainer workload not found for username={}, creating new document", username);
                    TrainerWorkload workload = new TrainerWorkload();
                    workload.setTrainerUsername(username);
                    workload.setTrainerFirstName(request.getTrainerFirstName());
                    workload.setTrainerLastName(request.getTrainerLastName());
                    workload.setTrainerStatus(request.getIsActive());
                    return workload;
                });

        TrainerWorkload.YearSummary yearSummary = summary.getYears().stream()
                .filter(y -> y.getYear() == year)
                .findFirst()
                .orElseGet(() -> {
                    TrainerWorkload.YearSummary newYearSummary = new TrainerWorkload.YearSummary();
                    newYearSummary.setYear(year);
                    summary.getYears().add(newYearSummary);
                    log.debug("Created new year={} workload structure", year);
                    return newYearSummary;
                });

        TrainerWorkload.MonthSummary monthSummary = yearSummary.getMonths().stream()
                .filter(m -> m.getMonth() == month)
                .findFirst()
                .orElseGet(() -> {
                    TrainerWorkload.MonthSummary newMonthSummary = new TrainerWorkload.MonthSummary();
                    newMonthSummary.setMonth(month);
                    newMonthSummary.setTotalDuration(actionType == Action.ADD ? duration : 0L);
                    yearSummary.getMonths().add(newMonthSummary);
                    log.debug("Created new month={} workload with duration={}", month, newMonthSummary.getTotalDuration());
                    return newMonthSummary;
                });

        long oldDuration = monthSummary.getTotalDuration();
        if (actionType == Action.ADD) {
            monthSummary.setTotalDuration(oldDuration + duration);
            log.debug("Updated existing month={} workload: {} -> {}", month, oldDuration, monthSummary.getTotalDuration());
        } else if (actionType == Action.DELETE) {
            monthSummary.setTotalDuration(Math.max(0L, oldDuration - duration));
            log.debug("Decreased workload for month={} from {} -> {}", month, oldDuration, monthSummary.getTotalDuration());
        }

        summary.setTrainerFirstName(request.getTrainerFirstName());
        summary.setTrainerLastName(request.getTrainerLastName());
        summary.setTrainerStatus(request.getIsActive());

        repository.save(summary);
        log.info("Transaction END: workload updated successfully for trainer={}", username);
    }
}
