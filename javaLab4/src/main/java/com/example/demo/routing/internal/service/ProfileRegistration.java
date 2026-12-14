package com.example.demo.routing.internal.service;

import com.example.demo.identity.AccountService;
import com.example.demo.identity.Role;
import com.example.demo.identity.UserResponse;
import com.example.demo.routing.internal.dto.DriverRegistrationRequest;
import com.example.demo.routing.internal.dto.RegistrationRequest;
import com.example.demo.routing.internal.entity.Driver;
import com.example.demo.routing.internal.repository.CustomerRepository;
import com.example.demo.routing.internal.repository.DriverRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ProfileRegistration {
    private final AccountService accounts;
    private final CustomerRepository customers;
    private final DriverRepository drivers;

    public UserResponse registerCustomer(RegistrationRequest request) {
        var user = accounts.createProfileAccount(request.username(), request.password(), Role.CUSTOMER);
        var customer = request.customer().toEntity();
        customer.setUser(user);
        customers.saveAndFlush(customer);
        return UserResponse.from(user);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse registerDriver(DriverRegistrationRequest request) {
        var user = accounts.createProfileAccount(request.username(), request.password(), Role.DRIVER);
        var driver = new Driver(request.name(), request.email(), request.phone());
        driver.setUser(user);
        drivers.saveAndFlush(driver);
        return UserResponse.from(user);
    }
}
