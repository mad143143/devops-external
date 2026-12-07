package com.pulseops.service;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IncidentRepository extends JpaRepository<Incident, Long> {
    Optional<Incident> findFirstByServiceIdAndStatus(Long serviceId, String status);
    List<Incident> findByServiceIdAndStatus(Long serviceId, String status);
}
