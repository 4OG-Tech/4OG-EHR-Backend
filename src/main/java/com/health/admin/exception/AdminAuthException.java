package com.health.admin.exception;

import org.springframework.http.HttpStatus;

/**
 * Custom exception for admin authentication errors
 */
public class AdminAuthException extends RuntimeException {

    private final HttpStatus status;
    private final String errorCode;

    public AdminAuthException(String message) {
        super(message);
        this.status = HttpStatus.UNAUTHORIZED;
        this.errorCode = "ADMIN_AUTH_ERROR";
    }

    public AdminAuthException(String message, HttpStatus status) {
        super(message);
        this.status = status;
        this.errorCode = "ADMIN_AUTH_ERROR";
    }

    public AdminAuthException(String message, HttpStatus status, String errorCode) {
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

    // Static factory methods for common exceptions
    public static AdminAuthException invalidCredentials() {
        return new AdminAuthException("Invalid email or password", HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS");
    }

    public static AdminAuthException userNotFound() {
        return new AdminAuthException("User not found", HttpStatus.UNAUTHORIZED, "USER_NOT_FOUND");
    }

    public static AdminAuthException accountLocked() {
        return new AdminAuthException("Account is locked. Please try again later", HttpStatus.FORBIDDEN, "ACCOUNT_LOCKED");
    }

    public static AdminAuthException accountInactive() {
        return new AdminAuthException("Account is inactive. Please contact support", HttpStatus.FORBIDDEN, "ACCOUNT_INACTIVE");
    }

    public static AdminAuthException invalidToken() {
        return new AdminAuthException("Invalid or expired token", HttpStatus.UNAUTHORIZED, "INVALID_TOKEN");
    }

    public static AdminAuthException tokenExpired() {
        return new AdminAuthException("Token has expired", HttpStatus.UNAUTHORIZED, "TOKEN_EXPIRED");
    }
}
