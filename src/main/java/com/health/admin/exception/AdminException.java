package com.health.admin.exception;

import org.springframework.http.HttpStatus;

public class AdminException extends RuntimeException {

    private final HttpStatus status;
    private final String errorCode;

    public AdminException(String message) {
        super(message);
        this.status = HttpStatus.INTERNAL_SERVER_ERROR;
        this.errorCode = "ADMIN_ERROR";
    }

    public AdminException(String message, HttpStatus status) {
        super(message);
        this.status = status;
        this.errorCode = "ADMIN_ERROR";
    }

    public AdminException(String message, HttpStatus status, String errorCode) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
