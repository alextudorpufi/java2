package com.example.demo.optimization.internal;

import com.example.demo.routing.internal.repository.ScenarioRepository;

// Imported only by the negative architecture test.
final class ForbiddenScenarioRepositoryAccess {
    private final ScenarioRepository scenarios;

    ForbiddenScenarioRepositoryAccess(ScenarioRepository scenarios) {
        this.scenarios = scenarios;
    }
}
