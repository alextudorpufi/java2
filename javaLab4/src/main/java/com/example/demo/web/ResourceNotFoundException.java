package com.example.demo.web;

public class ResourceNotFoundException extends IllegalArgumentException {
    public ResourceNotFoundException(String resource, Long id) {
        super(resource + " not found: " + id);
    }
}
