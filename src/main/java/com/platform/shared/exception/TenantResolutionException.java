package com.platform.shared.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when tenant cannot be resolved from request context.
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class TenantResolutionException extends PlatformException {

    public TenantResolutionException(String message) {
        super("TENANT_RESOLUTION_FAILED", message, HttpStatus.BAD_REQUEST);
    }
}
