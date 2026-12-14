package com.example.demo.dispatch.internal;

import com.example.demo.optimization.outbox.OptimizationOutbox;
import com.example.demo.optimization.outbox.OptimizationQueued;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@Configuration
@EnableScheduling
@EnableAsync
@ConditionalOnProperty(name = "app.optimization.dispatch-enabled", havingValue = "true", matchIfMissing = true)
public class OptimizationDispatcher {
    private static final Logger log = LoggerFactory.getLogger(OptimizationDispatcher.class);
    private final OptimizationOutbox outbox;
    private final OptimizationPublisher publisher;
    public OptimizationDispatcher(OptimizationOutbox outbox, OptimizationPublisher publisher) {
        this.outbox = outbox;
        this.publisher = publisher;
    }
    @ApplicationModuleListener(id = "optimization-dispatch")
    public void on(OptimizationQueued event) throws Exception {
        try {
            publisher.publish(event.requestId());
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw interrupted;
        }
    }

    @Scheduled(fixedDelayString = "${app.optimization.dispatch-delay-ms:2000}")
    public void dispatch() {
        for (var requestId : outbox.pending()) {
            try {
                publisher.publish(requestId);
            } catch (Exception failure) {
                if (failure instanceof InterruptedException) Thread.currentThread().interrupt();
                log.warn("Publication of optimization {} failed; will retry: {}", requestId, failure.toString());
                break;
            }
        }
    }
}
