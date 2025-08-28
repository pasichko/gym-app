package com.epam.gymapp.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class TrainingMetrics {
    private final Counter trainingCreatedCounter;

    public TrainingMetrics(MeterRegistry registry) {
        this.trainingCreatedCounter = Counter.builder("training_created_total")
                .description("Total number of trainings created")
                .tag("source", "api")
                .register(registry);
    }

    public void incrementCreated() {
        trainingCreatedCounter.increment();
    }
}
