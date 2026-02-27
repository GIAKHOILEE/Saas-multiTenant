package com.platform.shared.exception;

import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends PlatformException {

    public ResourceNotFoundException(String resource, String identifier) {
        super("RESOURCE_NOT_FOUND",
                String.format("%s not found with identifier: %s", resource, identifier),
                HttpStatus.NOT_FOUND);
    }

    public ResourceNotFoundException(String resource) {
        super("RESOURCE_NOT_FOUND",
                String.format("%s not found", resource),
                HttpStatus.NOT_FOUND);
    }
}
