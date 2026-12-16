package com.eduflow.infra.shared.health;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.boot.health.registry.DefaultHealthContributorRegistry;

class HealthResourceDownTest {
    @Test
    void readinessIsDownWithServiceUnavailableWhenTheDatabaseCheckFails() {
        DefaultHealthContributorRegistry registry = new DefaultHealthContributorRegistry();
        registry.registerContributor("db", (HealthIndicator) () -> Health.down().build());

        var response = new HealthResource(registry).readiness();

        assertEquals(503, response.getStatusCode().value());
        assertEquals("DOWN", response.getBody().status());
        assertEquals("DOWN", response.getBody().checks().getFirst().data().get("<default>"));
        assertEquals(200, new HealthResource(registry).liveness().getStatusCode().value());
    }
}
