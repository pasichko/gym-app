package com.epam.gymapp.health;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import java.io.File;

@Component
public class DiskSpaceHealthIndicator implements HealthIndicator {
    private static final long MIN_FREE_SPACE = 100 * 1024 * 1024; // 100 MB

    @Override
    public Health health() {
        File root = new File("/");
        long freeSpace = root.getFreeSpace();

        if (freeSpace >= MIN_FREE_SPACE) {
            return Health.up()
                    .withDetail("diskFree", freeSpace)
                    .withDetail("threshold", MIN_FREE_SPACE)
                    .build();
        } else {
            return Health.down()
                    .withDetail("diskFree", freeSpace)
                    .withDetail("threshold", MIN_FREE_SPACE)
                    .build();
        }
    }
}
