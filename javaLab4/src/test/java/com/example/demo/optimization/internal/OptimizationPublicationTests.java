package com.example.demo.optimization.internal;

import com.example.demo.dispatch.internal.OptimizationPublisher;
import com.example.demo.optimization.outbox.OptimizationQueued;
import com.example.demo.routing.internal.entity.Scenario;
import com.example.demo.routing.internal.repository.ScenarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.modulith.events.IncompleteEventPublications;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:optimization-publications;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "app.optimization.dispatch-enabled=true"
})
@ActiveProfiles("test")
class OptimizationPublicationTests {
    @Autowired OptimizationService optimization;
    @Autowired OptimizationPublisher publisher;
    @Autowired ScenarioRepository scenarios;
    @Autowired OptimizationJobRepository jobs;
    @Autowired IncompleteEventPublications publications;
    @Autowired JdbcTemplate jdbc;
    @Autowired TransactionTemplate transactions;
    @MockitoBean KafkaTemplate<String, String> kafka;
    @MockitoBean TaskScheduler scheduler;

    @Test
    void committedEventSurvivesFailedDispatchAndCanBeReplayed() throws Exception {
        long scenarioId = createScenario();
        when(kafka.send(anyString(), anyString(), anyString()))
                .thenReturn(CompletableFuture.failedFuture(new IllegalStateException("Broker offline")))
                .thenReturn(CompletableFuture.completedFuture(null));

        var job = optimization.submit(scenarioId);

        await().atMost(Duration.ofSeconds(10)).untilAsserted(() -> {
            assertThat(publicationCount(job.requestId(), false)).isEqualTo(1);
            assertThat(jdbc.queryForObject("""
                    select status from event_publication where serialized_event like ?
                    """, String.class, eventPattern(job.requestId()))).isEqualTo("FAILED");
        });
        assertThat(jobs.findById(job.requestId()).orElseThrow().published).isFalse();

        publications.resubmitIncompletePublications(
                publication -> publication.getEvent().equals(new OptimizationQueued(job.requestId())));

        await().atMost(Duration.ofSeconds(10)).untilAsserted(() ->
                assertThat(publicationCount(job.requestId(), true)).isEqualTo(1));
        assertThat(jobs.findById(job.requestId()).orElseThrow().published).isTrue();

        publisher.publish(job.requestId());
        verify(kafka, times(2)).send(anyString(), eq(job.requestId().toString()), anyString());
    }

    @Test
    void rolledBackJobLeavesNoEventPublication() {
        long scenarioId = createScenario();

        var job = transactions.execute(status -> {
            var queued = optimization.submit(scenarioId);
            assertThat(publicationCount(queued.requestId(), false)).isEqualTo(1);
            status.setRollbackOnly();
            return queued;
        });

        assertThat(jobs.findById(job.requestId())).isEmpty();
        assertThat(publicationCount(job.requestId(), false)).isZero();
        verify(kafka, never()).send(anyString(), eq(job.requestId().toString()), anyString());
    }

    private long createScenario() {
        var scenario = new Scenario();
        scenario.setName("Event dispatch scenario");
        return scenarios.save(scenario).getId();
    }

    private long publicationCount(UUID requestId, boolean complete) {
        return jdbc.queryForObject("""
                select count(*) from event_publication
                where event_type = ? and listener_id = 'optimization-dispatch' and serialized_event like ?
                  and (completion_date is not null) = ?
                """, Long.class, OptimizationQueued.class.getName(), eventPattern(requestId), complete);
    }

    private static String eventPattern(UUID requestId) {
        return "%" + requestId + "%";
    }
}
