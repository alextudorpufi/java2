package com.example.demo.routing.inputs;

import java.math.BigDecimal;
import java.util.List;

/** Supplies the current optimization inputs for a scenario. */
public interface ScenarioInputs {
    Snapshot snapshot(long scenarioId);

    record Snapshot(List<Vehicle> vehicles, List<Delivery> deliveries) {}
    record Vehicle(long id, BigDecimal capacity, Location depot) {}
    record Delivery(long id, BigDecimal quantity, Location destination) {}
    record Location(double latitude, double longitude) {}
}
