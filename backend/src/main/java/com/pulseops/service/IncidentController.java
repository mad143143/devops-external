package com.pulseops.service;

import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/incidents")
public class IncidentController {
    private final IncidentRepository repo;

    public IncidentController(IncidentRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Incident> list() {
        return repo.findAll(Sort.by(Sort.Direction.DESC, "openedAt"));
    }
}
