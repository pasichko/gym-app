package com.epam.trainerworkload.messaging;

import com.epam.trainerworkload.dto.WorkloadRequest;
import com.epam.trainerworkload.service.WorkloadService;
import com.epam.trainerworkload.util.JwtUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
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
    private final ObjectMapper objectMapper;

    public TrainerWorkloadConsumer(WorkloadService workloadService,
                                   JwtUtils jwtUtils,
                                   UserDetailsService userDetailsService, ObjectMapper objectMapper) {
        this.workloadService = workloadService;
        this.jwtUtils = jwtUtils;
        this.userDetailsService = userDetailsService;
        this.objectMapper = objectMapper;
    }

    @JmsListener(destination = "training.workload.queue")
    public void receiveMessage(Map<String, Object> payload) {
        String requestJson = (String) payload.get("request");
        String bearerToken = (String) payload.get("token");

        try {
            WorkloadRequest request = objectMapper.readValue(requestJson, WorkloadRequest.class);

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
