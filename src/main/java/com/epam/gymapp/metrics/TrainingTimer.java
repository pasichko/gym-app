package com.epam.gymapp.metrics;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

import java.util.function.Supplier;

@Component
public class TrainingTimer {

    private final Timer trainingCreationTimer;

    public TrainingTimer(MeterRegistry registry) {
        this.trainingCreationTimer = Timer.builder("training_creation_duration_seconds")
                .description("Time taken to create a training")
                .publishPercentiles(0.5, 0.95, 0.99) // p50, p95, p99
                .publishPercentileHistogram()
                .register(registry);
    }

    public <T> T record(Supplier<T> action) {
        return trainingCreationTimer.record(action);
    }
}
