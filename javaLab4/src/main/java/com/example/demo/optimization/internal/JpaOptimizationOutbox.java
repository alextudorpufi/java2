package com.example.demo.optimization.internal;

import com.example.demo.optimization.outbox.OptimizationOutbox;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
class JpaOptimizationOutbox implements OptimizationOutbox {
    private final OptimizationJobRepository jobs;

    @Override
    @Transactional(readOnly = true)
    public List<UUID> pending() {
        return jobs.findTop20ByPublishedFalseOrderByIdAsc().stream().map(job -> job.id).toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publish(UUID requestId, Sender sender) throws Exception {
        var job = jobs.findLocked(requestId).orElseThrow();
        if (job.published) return;
        sender.send(job.requestJson);
        job.published = true;
    }
}
