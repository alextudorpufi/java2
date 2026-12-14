package com.example.demo.optimization.internal;

import com.example.demo.optimization.outbox.OptimizationQueued;
import com.example.demo.routing.inputs.ScenarioInputs;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.modulith.test.PublishedEvents;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ApplicationModuleTest
@ActiveProfiles("test")
@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:optimization-module;MODE=PostgreSQL;DB_CLOSE_DELAY=-1")
class OptimizationModuleTests {
    @Autowired OptimizationService optimization;
    @MockitoBean ScenarioInputs scenarios;

    @Test
    void enqueuesAJobAndPublishesItsIdentifier(PublishedEvents events) {
        long scenarioId = 12;
        when(scenarios.snapshot(scenarioId)).thenReturn(new ScenarioInputs.Snapshot(List.of(), List.of()));

        var job = optimization.submit(scenarioId);

        assertThat(optimization.find(job.requestId())).isEqualTo(job);
        assertThat(job.status()).isEqualTo("QUEUED");
        assertThat(events.ofType(OptimizationQueued.class)).containsExactly(new OptimizationQueued(job.requestId()));
    }
}
