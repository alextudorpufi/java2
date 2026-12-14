package com.example.demo.routing.internal.controller;

import com.example.demo.identity.UserResponse;
import com.example.demo.routing.internal.dto.DriverRegistrationRequest;
import com.example.demo.routing.internal.dto.RegistrationRequest;
import com.example.demo.routing.internal.service.ProfileRegistration;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@Profile("!keycloak")
@RequiredArgsConstructor
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class ProfileRegistrationController {
    private final ProfileRegistration profiles;

    @io.swagger.v3.oas.annotations.security.SecurityRequirements
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegistrationRequest request) {
        return profiles.registerCustomer(request);
    }

    @PostMapping("/api/users/drivers")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse registerDriver(@Valid @RequestBody DriverRegistrationRequest request) {
        return profiles.registerDriver(request);
    }
}
