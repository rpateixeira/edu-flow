package com.eduflow.infra.shared.health;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.boot.health.contributor.HealthContributor;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.boot.health.contributor.Status;
import org.springframework.boot.health.registry.HealthContributorRegistry;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Keeps the health contract used before the Spring Boot migration (/q/health, /q/health/ready, /q/health/live,
 * MicroProfile/SmallRye JSON format). The database check delegates to the Actuator "db" health indicator
 * (DataSourceHealthIndicator), which validates a real H2 connection.
 */
@RestController
@RequestMapping(path = "/q/health", produces = MediaType.APPLICATION_JSON_VALUE)
public class HealthResource {
    static final String DATABASE_CHECK = "Database connections health check";

    private final HealthContributorRegistry registry;

    public HealthResource(HealthContributorRegistry registry) {
        this.registry = registry;
    }

    @GetMapping
    public ResponseEntity<HealthReport> health() {
        return report(List.of(databaseCheck()));
    }

    @GetMapping("/ready")
    public ResponseEntity<HealthReport> readiness() {
        return report(List.of(databaseCheck()));
    }

    @GetMapping("/live")
    public ResponseEntity<HealthReport> liveness() {
        return report(List.of());
    }

    private HealthCheck databaseCheck() {
        String status;
        try {
            HealthContributor contributor = registry.getContributor("db");
            status = contributor instanceof HealthIndicator indicator && Status.UP.equals(indicator.health().getStatus())
                    ? "UP" : "DOWN";
        } catch (RuntimeException exception) {
            status = "DOWN";
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("<default>", status);
        return new HealthCheck(DATABASE_CHECK, status, data);
    }

    private static ResponseEntity<HealthReport> report(List<HealthCheck> checks) {
        boolean up = checks.stream().allMatch(check -> "UP".equals(check.status()));
        return ResponseEntity.status(up ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE)
                .body(new HealthReport(up ? "UP" : "DOWN", checks));
    }

    public record HealthReport(String status, List<HealthCheck> checks) {
    }

    public record HealthCheck(String name, String status, Map<String, Object> data) {
    }
}
