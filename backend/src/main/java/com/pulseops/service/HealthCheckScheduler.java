package com.pulseops.service;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@Configuration
@EnableScheduling
@ConditionalOnProperty(name = "pulseops.monitoring.enabled", havingValue = "true", matchIfMissing = true)
public class HealthCheckScheduler {
    private final HealthChecker checker;

    public HealthCheckScheduler(HealthChecker checker) {
        this.checker = checker;
    }

    @Scheduled(initialDelay = 5000, fixedDelayString = "${pulseops.monitoring.interval-ms:10000}")
    public void run() {
        checker.checkAll();
    }
}
