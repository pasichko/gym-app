package com.epam.trainerworkload.messaging;

import com.epam.trainerworkload.dto.WorkloadRequest;
import com.epam.trainerworkload.service.WorkloadService;
import com.epam.trainerworkload.util.JwtUtils;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class TrainerWorkloadConsumer {
    private final WorkloadService workloadService;
    private final JwtUtils jwtUtils;
    private final UserDetailsService userDetailsService;

    public TrainerWorkloadConsumer(WorkloadService workloadService,
                                   JwtUtils jwtUtils,
                                   UserDetailsService userDetailsService) {
        this.workloadService = workloadService;
        this.jwtUtils = jwtUtils;
        this.userDetailsService = userDetailsService;
    }

    @JmsListener(destination = "training.workload.queue")
    public void receiveMessage(Map<String, Object> payload) {
        WorkloadRequest request = (WorkloadRequest) payload.get("request");
        String bearerToken = (String) payload.get("token");

        try {
            String token = bearerToken.replace("Bearer ", "");
            String username = jwtUtils.extractUsername(token);
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            if (!jwtUtils.validateToken(token, userDetails)) {
                throw new IllegalArgumentException("Invalid JWT token");
            }

            workloadService.updateWorkload(request);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
