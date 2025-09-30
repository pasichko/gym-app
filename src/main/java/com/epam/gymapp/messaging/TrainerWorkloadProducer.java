package com.epam.gymapp.messaging;

import com.epam.gymapp.dto.WorkloadRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class TrainerWorkloadProducer {
    private final JmsTemplate jmsTemplate;
    private final String workloadQueueName;

    public TrainerWorkloadProducer(JmsTemplate jmsTemplate,
                                   @Value("${training.workload.queue}") String workloadQueueName) {
        this.jmsTemplate = jmsTemplate;
        this.workloadQueueName = workloadQueueName;
    }

    public void sendWorkload(WorkloadRequest request, String token) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("request", request);
        payload.put("token", token);

        jmsTemplate.convertAndSend(workloadQueueName, payload);
    }
}
