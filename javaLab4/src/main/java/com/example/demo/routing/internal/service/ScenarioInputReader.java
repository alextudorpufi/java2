package com.example.demo.routing.internal.service;

import com.example.demo.routing.inputs.ScenarioInputs;
import com.example.demo.routing.internal.repository.ScenarioRepository;
import com.example.demo.web.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;

@Service
@RequiredArgsConstructor
class ScenarioInputReader implements ScenarioInputs {
    private final ScenarioRepository scenarios;

    @Override
    @Transactional(readOnly = true)
    public Snapshot snapshot(long scenarioId) {
        var scenario = scenarios.findById(scenarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Scenario", scenarioId));
        var vehicles = scenario.getVehicles().stream()
                .filter(vehicle -> vehicle.isAvailable())
                .sorted(Comparator.comparing(vehicle -> vehicle.getId()))
                .map(vehicle -> new Vehicle(vehicle.getId(), vehicle.getCapacity(), new Location(
                        vehicle.getDepot().getLatitude().doubleValue(), vehicle.getDepot().getLongitude().doubleValue())))
                .toList();
        var deliveries = scenario.getDeliveries().stream()
                .sorted(Comparator.comparing(delivery -> delivery.getId()))
                .map(delivery -> new Delivery(delivery.getId(), delivery.getQuantity(), new Location(
                        delivery.getCustomer().getLatitude().doubleValue(), delivery.getCustomer().getLongitude().doubleValue())))
                .toList();
        return new Snapshot(vehicles, deliveries);
    }
}
