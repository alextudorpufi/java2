package com.example.demo.routing.internal.repository;

import com.example.demo.routing.internal.entity.Driver;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DriverRepository extends JpaRepository<Driver, Long> {
}
