package com.example.demo;

import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.core.Violations;
import org.springframework.modulith.docs.Documenter;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ModulithArchitectureTests {
    private final ApplicationModules modules = ApplicationModules.of(DemoApplication.class);

    @Test
    void verifiesProductionModules() {
        modules.verify();
    }

    @Test
    void rejectsOptimizationAccessToRoutingRepository() {
        ImportOption production = new ImportOption.DoNotIncludeTests();
        var withViolation = ApplicationModules.of(DemoApplication.class,
                location -> production.includes(location)
                        || location.contains("ForbiddenScenarioRepositoryAccess.class"));

        assertThatThrownBy(withViolation::verify)
                .isInstanceOf(Violations.class)
                .hasMessageContaining("ForbiddenScenarioRepositoryAccess")
                .hasMessageContaining("ScenarioRepository");
    }

    @Test
    void documentsModuleDependencies() {
        new Documenter(modules).writeDocumentation();
    }
}
