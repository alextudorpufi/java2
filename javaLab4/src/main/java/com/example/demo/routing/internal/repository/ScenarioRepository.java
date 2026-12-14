package com.example.demo.routing.internal.repository;

import com.example.demo.routing.internal.entity.Scenario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ScenarioRepository extends JpaRepository<Scenario, Long> {
}
