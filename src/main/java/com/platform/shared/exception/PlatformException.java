package com.platform.shared.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Base exception for all platform-specific exceptions.
 * Carries an error code and HTTP status for consistent error handling.
 */
@Getter
public class PlatformException extends RuntimeException {

    private final String errorCode;
    private final HttpStatus status;

    public PlatformException(String errorCode, String message, HttpStatus status) {
        super(message);
        this.errorCode = errorCode;
        this.status = status;
    }

    public PlatformException(String errorCode, String message, HttpStatus status, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.status = status;
    }
}
