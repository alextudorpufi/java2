package com.example.demo.optimization.outbox;

import java.util.UUID;

/** An optimization job and its request snapshot have been queued. */
public record OptimizationQueued(UUID requestId) {}
