package com.pulseops.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class MonitoredServiceRepositoryTest {
    @Autowired
    MonitoredServiceRepository repo;

    @Test
    void savesAndFindsService() {
        MonitoredService s = new MonitoredService();
        s.setName("Payment API");
        s.setUrl("http://localhost:9000/health");
        MonitoredService saved = repo.save(s);
        assertNotNull(saved.getId());
        assertEquals("UNKNOWN", repo.findById(saved.getId()).get().getStatus());
    }
}
