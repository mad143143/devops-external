package com.pulseops.service;

import jakarta.validation.Valid;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/services")
public class MonitoredServiceController {
    private final MonitoredServiceRepository repo;
    private final IncidentRepository incidents;

    public MonitoredServiceController(MonitoredServiceRepository repo, IncidentRepository incidents) {
        this.repo = repo;
        this.incidents = incidents;
    }

    @GetMapping
    public List<MonitoredService> list() {
        return repo.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MonitoredService create(@Valid @RequestBody MonitoredService s) {
        return repo.save(s);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        incidents.findByServiceIdAndStatus(id, "OPEN").forEach(i -> {
            i.setStatus("RESOLVED");
            i.setResolvedAt(Instant.now());
            incidents.save(i);
        });
        repo.deleteById(id);
    }
}
