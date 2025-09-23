package com.epam.trainerworkload.service;

import com.epam.trainerworkload.dto.WorkloadRequest;
import com.epam.trainerworkload.entity.TrainerWorkload;
import com.epam.trainerworkload.repo.WorkloadRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class WorkloadService {
    @Autowired
    private WorkloadRepository repository;

    @Transactional
    public void updateWorkload(WorkloadRequest request) {
        String actionType = request.getActionType();
        int year = request.getTrainingDate().getYear();
        int month = request.getTrainingDate().getMonthValue();

        TrainerWorkload workload = repository.findByTrainerUsernameAndYearAndMonth(request.getTrainerUsername(), year, month)
                .orElseGet(() -> new TrainerWorkload(
                        request.getTrainerUsername(),
                        request.getTrainerFirstName(),
                        request.getTrainerLastName(),
                        request.getIsActive(),
                        year,
                        month,
                        0));

        if (actionType.equalsIgnoreCase("ADD")) {
            workload.setTotalDuration(workload.getTotalDuration() + request.getTrainingDuration());
        } else if (actionType.equalsIgnoreCase("DELETE")) {
            workload.setTotalDuration(Math.max(0, workload.getTotalDuration() - request.getTrainingDuration()));
        }
        repository.save(workload);
    }
}
