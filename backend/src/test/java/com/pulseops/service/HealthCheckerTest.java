package com.pulseops.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class HealthCheckerTest {
    @Autowired HealthChecker checker;
    @Autowired MonitoredServiceRepository services;
    @Autowired IncidentRepository incidents;

    @Test
    void opensOnlyOneIncidentWhenServiceIsDown() {
        MonitoredService s = new MonitoredService();
        s.setName("Down API");
        s.setUrl("http://localhost:59999/health");
        s = services.save(s);

        checker.check(s);
        checker.check(s);

        assertEquals("DOWN", services.findById(s.getId()).get().getStatus());
        Long id = s.getId();
        long open = incidents.findAll().stream()
                .filter(i -> id.equals(i.getServiceId()) && "OPEN".equals(i.getStatus()))
                .count();
        assertEquals(1, open);
    }
}
