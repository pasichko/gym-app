package com.epam.trainerworkload.messaging;

import com.epam.trainerworkload.dto.WorkloadRequest;
import com.epam.trainerworkload.service.WorkloadService;
import com.epam.trainerworkload.util.JwtUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.Map;

import static org.mockito.Mockito.*;

class TrainerWorkloadConsumerTest {
    private WorkloadService workloadService;
    private JwtUtils jwtUtils;
    private UserDetailsService userDetailsService;
    private TrainerWorkloadConsumer consumer;
    private ObjectMapper  objectMapper =  new ObjectMapper();

    @BeforeEach
    void setUp() {
        workloadService = mock(WorkloadService.class);
        jwtUtils = mock(JwtUtils.class);
        userDetailsService = mock(UserDetailsService.class);
        consumer = new TrainerWorkloadConsumer(workloadService, jwtUtils, userDetailsService, objectMapper);
    }

    @Test
    void receiveMessage_validToken_callsWorkloadService() throws Exception {
        WorkloadRequest request = new WorkloadRequest();
        request.setTrainerUsername("test");
        request.setTrainerFirstName("first");
        request.setTrainerLastName("last");
        request.setActive(true);

        String token = "Bearer valid-token";
        String requestJson = objectMapper.writeValueAsString(request);

        Map<String, Object> payload = Map.of(
                "request", requestJson,
                "token", token
        );

        UserDetails userDetails = mock(UserDetails.class);

        when(jwtUtils.extractUsername("valid-token")).thenReturn("user");
        when(userDetailsService.loadUserByUsername("user")).thenReturn(userDetails);
        when(jwtUtils.validateToken("valid-token", userDetails)).thenReturn(true);

        consumer.receiveMessage(payload);

        verify(workloadService, times(1)).updateWorkload(any(WorkloadRequest.class));
    }

}
