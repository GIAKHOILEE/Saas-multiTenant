package com.platform.shared.exception;

import org.springframework.http.HttpStatus;

public class UnauthorizedException extends PlatformException {

    public UnauthorizedException(String message) {
        super("UNAUTHORIZED", message, HttpStatus.UNAUTHORIZED);
    }

    public UnauthorizedException() {
        super("UNAUTHORIZED", "Authentication required", HttpStatus.UNAUTHORIZED);
    }
}
