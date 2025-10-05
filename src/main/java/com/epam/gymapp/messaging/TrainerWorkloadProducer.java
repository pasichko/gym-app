package com.epam.gymapp.messaging;

import com.epam.gymapp.dto.WorkloadRequest;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class TrainerWorkloadProducer {
    private final JmsTemplate jmsTemplate;
    private final String workloadQueueName;
    private final ObjectMapper objectMapper;

    public TrainerWorkloadProducer(JmsTemplate jmsTemplate,
                                   @Value("${training.workload.queue}") String workloadQueueName,
                                   ObjectMapper objectMapper) {
        this.jmsTemplate = jmsTemplate;
        this.workloadQueueName = workloadQueueName;
        this.objectMapper = objectMapper;
    }

    public void sendWorkload(WorkloadRequest request, String token) {
        Map<String, Object> payload = new HashMap<>();
        try {
            payload.put("request", objectMapper.writeValueAsString(request));
            payload.put("token", token);

            jmsTemplate.convertAndSend(workloadQueueName, payload);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize WorkloadRequest", e);
        }
    }
}
