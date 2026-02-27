package com.platform.shared.exception;

import org.springframework.http.HttpStatus;

public class ForbiddenException extends PlatformException {

    public ForbiddenException(String message) {
        super("FORBIDDEN", message, HttpStatus.FORBIDDEN);
    }

    public ForbiddenException() {
        super("FORBIDDEN", "Access denied", HttpStatus.FORBIDDEN);
    }
}
