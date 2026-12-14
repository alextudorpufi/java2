package com.example.demo.routing.internal.exception;

import com.example.demo.web.ResourceNotFoundException;
public class CustomerNotFoundException extends ResourceNotFoundException {
    public CustomerNotFoundException(Long id) {
        super("Customer", id);
    }
}
