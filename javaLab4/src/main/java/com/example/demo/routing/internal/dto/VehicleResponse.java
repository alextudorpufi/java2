package com.example.demo.routing.internal.dto;

import com.example.demo.routing.internal.entity.Vehicle;
import java.math.BigDecimal;

public record VehicleResponse(Long id, String name, BigDecimal capacity, Long depotId, boolean available) {
    public static VehicleResponse from(Vehicle vehicle) {
        return new VehicleResponse(vehicle.getId(), vehicle.getName(), vehicle.getCapacity(),
                vehicle.getDepot().getId(), vehicle.isAvailable());
    }
}
