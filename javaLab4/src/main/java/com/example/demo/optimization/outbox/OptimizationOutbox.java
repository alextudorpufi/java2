package com.example.demo.optimization.outbox;

import java.util.List;
import java.util.UUID;

public interface OptimizationOutbox {
    List<UUID> pending();

    /** Sends under the job lock and records success only after the sender returns. */
    void publish(UUID requestId, Sender sender) throws Exception;

    @FunctionalInterface
    interface Sender {
        void send(String payload) throws Exception;
    }
}
