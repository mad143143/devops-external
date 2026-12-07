package com.pulseops.service;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;

@Entity
@Table(name = "monitored_services")
public class MonitoredService {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String name;

    @NotBlank
    private String url;

    private String status = "UNKNOWN";
    private Instant createdAt = Instant.now();
    private Instant lastCheckedAt;
    private Long responseTimeMs;

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getLastCheckedAt() { return lastCheckedAt; }
    public void setLastCheckedAt(Instant t) { this.lastCheckedAt = t; }
    public Long getResponseTimeMs() { return responseTimeMs; }
    public void setResponseTimeMs(Long ms) { this.responseTimeMs = ms; }
}
