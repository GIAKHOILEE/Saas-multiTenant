package com.platform.shared.exception;

import org.springframework.http.HttpStatus;

public class BusinessException extends PlatformException {

    public BusinessException(String message) {
        super("BUSINESS_ERROR", message, HttpStatus.UNPROCESSABLE_ENTITY);
    }

    public BusinessException(String errorCode, String message) {
        super(errorCode, message, HttpStatus.UNPROCESSABLE_ENTITY);
    }
}
