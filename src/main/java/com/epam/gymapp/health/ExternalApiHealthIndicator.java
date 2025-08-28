package com.epam.gymapp.health;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class ExternalApiHealthIndicator implements HealthIndicator {
    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public Health health() {
        try {
            restTemplate.getForEntity("https://api.example.com/ping", String.class);

            return Health.up()
                    .withDetail("externalApi", "reachable")
                    .build();
        } catch (Exception ex) {
            return Health.down()
                    .withDetail("externalApi", "unreachable")
                    .withDetail("error", ex.getMessage())
                    .build();
        }
    }
}
