package com.rigsight.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }

    public static ResourceNotFoundException equipment(Long id) {
        return new ResourceNotFoundException("Equipment not found with id: " + id);
    }

    public static ResourceNotFoundException alert(Long id) {
        return new ResourceNotFoundException("Alert not found with id: " + id);
    }

    public static ResourceNotFoundException thresholdConfig(String type) {
        return new ResourceNotFoundException(
                "No threshold configuration found for equipment type: " + type);
    }
}
