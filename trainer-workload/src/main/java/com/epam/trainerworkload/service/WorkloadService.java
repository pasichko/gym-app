package com.epam.trainerworkload.service;

import com.epam.trainerworkload.dto.WorkloadRequest;
import com.epam.trainerworkload.document.TrainerWorkload;
import com.epam.trainerworkload.repo.TrainerWorkloadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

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
        String actionType = (request.getActionType() != null) ? request.getActionType() : "ADD";

        log.info("Transaction START: update workload for trainer={} actionType={} year={} month={} duration={}",
                username, actionType, year, month, duration);

        TrainerWorkload summary = repository.findByTrainerUsername(username)
                .orElseGet(() -> {
                    log.debug("Trainer workload not found for username={}, creating new document", username);
                    TrainerWorkload s = new TrainerWorkload();
                    s.setTrainerUsername(username);
                    s.setTrainerFirstName(request.getTrainerFirstName());
                    s.setTrainerLastName(request.getTrainerLastName());
                    s.setTrainerStatus(request.getIsActive());

                    TrainerWorkload.YearSummary ys = new TrainerWorkload.YearSummary();
                    ys.setYear(year);

                    TrainerWorkload.MonthSummary ms = new TrainerWorkload.MonthSummary();
                    ms.setMonth(month);
                    ms.setTotalDuration(actionType.equalsIgnoreCase("ADD") ? duration : 0L);

                    ys.getMonths().add(ms);
                    s.getYears().add(ys);
                    log.debug("Created new workload structure with year={} and month={}", year, month);
                    return s;
                });

        Optional<TrainerWorkload.YearSummary> yearOpt = summary.getYears().stream()
                .filter(y -> y.getYear() == year)
                .findFirst();

        if (yearOpt.isPresent()) {
            TrainerWorkload.YearSummary ys = yearOpt.get();
            Optional<TrainerWorkload.MonthSummary> monthOpt = ys.getMonths().stream()
                    .filter(m -> m.getMonth() == month)
                    .findFirst();

            if (monthOpt.isPresent()) {
                TrainerWorkload.MonthSummary ms = monthOpt.get();
                long oldDuration = ms.getTotalDuration();
                if (actionType.equalsIgnoreCase("ADD")) {
                    ms.setTotalDuration(oldDuration + duration);
                    log.debug("Updated existing month={} workload: {} -> {}", month, oldDuration, ms.getTotalDuration());
                } else if (actionType.equalsIgnoreCase("DELETE")) {
                    ms.setTotalDuration(Math.max(0L, oldDuration - duration));
                    log.debug("Decreased workload for month={} from {} -> {}", month, oldDuration, ms.getTotalDuration());
                }
            } else {
                TrainerWorkload.MonthSummary newMonth = new TrainerWorkload.MonthSummary();
                newMonth.setMonth(month);
                newMonth.setTotalDuration(actionType.equalsIgnoreCase("ADD") ? duration : 0L);
                ys.getMonths().add(newMonth);
                log.debug("Created new month={} workload with duration={}", month, newMonth.getTotalDuration());
            }
        } else {
            TrainerWorkload.YearSummary newYear = new TrainerWorkload.YearSummary();
            newYear.setYear(year);
            TrainerWorkload.MonthSummary newMonth = new TrainerWorkload.MonthSummary();
            newMonth.setMonth(month);
            newMonth.setTotalDuration(actionType.equalsIgnoreCase("ADD") ? duration : 0L);
            newYear.getMonths().add(newMonth);
            summary.getYears().add(newYear);
            log.debug("Created new year={} and month={} workload with duration={}", year, month, newMonth.getTotalDuration());
        }

        summary.setTrainerFirstName(request.getTrainerFirstName());
        summary.setTrainerLastName(request.getTrainerLastName());
        summary.setTrainerStatus(request.getIsActive());

        repository.save(summary);
        log.info("Transaction END: workload updated successfully for trainer={}", username);
    }
}