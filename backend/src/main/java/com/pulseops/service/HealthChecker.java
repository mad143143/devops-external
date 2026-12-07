package com.pulseops.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class HealthChecker {
    private final MonitoredServiceRepository services;
    private final IncidentRepository incidents;
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3)).build();

    public HealthChecker(MonitoredServiceRepository services, IncidentRepository incidents) {
        this.services = services;
        this.incidents = incidents;
    }

    public void checkAll() {
        services.findAll().forEach(this::check);
    }

    public void check(MonitoredService s) {
        long start = System.currentTimeMillis();
        String status;
        String error = null;
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(s.getUrl()))
                    .timeout(Duration.ofSeconds(3)).GET().build();
            int code = client.send(req, HttpResponse.BodyHandlers.discarding()).statusCode();
            if (code >= 200 && code < 400) {
                status = "UP";
            } else {
                status = "DOWN";
                error = "HTTP " + code;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            status = "DOWN";
            error = "Check interrupted";
        } catch (Exception e) {
            status = "DOWN";
            error = "No response (" + e.getClass().getSimpleName() + ")";
        }

        s.setStatus(status);
        s.setLastCheckedAt(Instant.now());
        s.setResponseTimeMs(System.currentTimeMillis() - start);
        services.save(s);

        Optional<Incident> open = incidents.findFirstByServiceIdAndStatus(s.getId(), "OPEN");
        if ("DOWN".equals(status) && open.isEmpty()) {
            Incident i = new Incident();
            i.setServiceId(s.getId());
            i.setServiceName(s.getName());
            i.setMessage(s.getName() + " is down: " + error);
            incidents.save(i);
        } else if ("UP".equals(status) && open.isPresent()) {
            Incident i = open.get();
            i.setStatus("RESOLVED");
            i.setResolvedAt(Instant.now());
            incidents.save(i);
        }
    }
}
