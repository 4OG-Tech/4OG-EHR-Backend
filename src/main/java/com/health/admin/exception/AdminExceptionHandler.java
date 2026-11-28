package com.health.admin.exception;

import java.io.IOException;

import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.health.constants.ResponseMessage;
import com.health.exception.ErrorDetailsDto;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice(basePackages = "com.health.admin")
public class AdminExceptionHandler {

    @ExceptionHandler(AdminException.class)
    public ResponseEntity<ErrorDetailsDto> handleAdminException(AdminException ex, WebRequest request) {
        String path = request.getDescription(false);
        log.error("Admin error at [{}]: {}", path, ex.getMessage());

        ErrorDetailsDto errorDetails = ErrorDetailsDto.setErrorDetails(
                ex.getStatus().value(), ex.getMessage(), path, ex.getErrorCode());

        return ResponseEntity.status(ex.getStatus())
                .contentType(MediaType.APPLICATION_JSON)
                .body(errorDetails);
    }

    @ExceptionHandler(AdminAuthException.class)
    public ResponseEntity<ErrorDetailsDto> handleAdminAuthException(AdminAuthException ex, WebRequest request) {
        String path = request.getDescription(false);
        log.warn("Admin auth error at [{}]: {}", path, ex.getMessage());

        ErrorDetailsDto errorDetails = ErrorDetailsDto.setErrorDetails(
                ex.getStatus().value(), ex.getMessage(), path, ex.getErrorCode());

        return ResponseEntity.status(ex.getStatus())
                .contentType(MediaType.APPLICATION_JSON)
                .body(errorDetails);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorDetailsDto> handleValidationExceptions(MethodArgumentNotValidException ex, WebRequest request) {
        String path = request.getDescription(false);
        StringBuilder message = new StringBuilder();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            message.append(fieldName).append(": ").append(error.getDefaultMessage()).append(", ");
        });

        ResponseMessage errorMessages = ResponseMessage.BAD_CLIENT_REQUEST;
        ErrorDetailsDto errorDetails = ErrorDetailsDto.setErrorDetails(
                errorMessages.getStatusCode(), message.toString(), path, errorMessages.getCode());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_JSON)
                .body(errorDetails);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorDetailsDto> handleMissingParam(MissingServletRequestParameterException ex, WebRequest request) {
        String path = request.getDescription(false);
        String message = "Missing required parameter: " + ex.getParameterName();
        log.warn("Missing parameter at [{}]: {}", path, message);

        ResponseMessage errorMessages = ResponseMessage.MISSING_PARAM;
        ErrorDetailsDto errorDetails = ErrorDetailsDto.setErrorDetails(
                errorMessages.getStatusCode(), message, path, errorMessages.getCode());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_JSON)
                .body(errorDetails);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorDetailsDto> handleTypeMismatch(MethodArgumentTypeMismatchException ex, WebRequest request) {
        String path = request.getDescription(false);
        String message = "Invalid value for parameter: " + ex.getName();
        log.warn("Type mismatch at [{}]: {}", path, message);

        ResponseMessage errorMessages = ResponseMessage.BAD_CLIENT_REQUEST;
        ErrorDetailsDto errorDetails = ErrorDetailsDto.setErrorDetails(
                errorMessages.getStatusCode(), message, path, errorMessages.getCode());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_JSON)
                .body(errorDetails);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorDetailsDto> handleIllegalArgument(IllegalArgumentException ex, WebRequest request) {
        String path = request.getDescription(false);
        log.warn("Invalid argument at [{}]: {}", path, ex.getMessage());

        ResponseMessage errorMessages = ResponseMessage.BAD_CLIENT_REQUEST;
        ErrorDetailsDto errorDetails = ErrorDetailsDto.setErrorDetails(
                errorMessages.getStatusCode(), ex.getMessage(), path, errorMessages.getCode());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_JSON)
                .body(errorDetails);
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ErrorDetailsDto> handleDataAccessException(DataAccessException ex, WebRequest request) {
        String path = request.getDescription(false);
        log.error("Database error at [{}]: {}", path, ex.getMessage(), ex);

        ResponseMessage errorMessages = ResponseMessage.INTERNAL_SERVICE_ERROR;
        ErrorDetailsDto errorDetails = ErrorDetailsDto.setErrorDetails(
                errorMessages.getStatusCode(), "A database error occurred. Please try again later.", path, errorMessages.getCode());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .contentType(MediaType.APPLICATION_JSON)
                .body(errorDetails);
    }

    @ExceptionHandler(IOException.class)
    public ResponseEntity<ErrorDetailsDto> handleIOException(IOException ex, WebRequest request) {
        String path = request.getDescription(false);
        log.error("IO error at [{}]: {}", path, ex.getMessage(), ex);

        ResponseMessage errorMessages = ResponseMessage.INTERNAL_SERVICE_ERROR;
        ErrorDetailsDto errorDetails = ErrorDetailsDto.setErrorDetails(
                errorMessages.getStatusCode(), "File operation failed.", path, errorMessages.getCode());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .contentType(MediaType.APPLICATION_JSON)
                .body(errorDetails);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDetailsDto> handleGenericException(Exception ex, WebRequest request) {
        String path = request.getDescription(false);
        log.error("Unexpected error at [{}]: {}", path, ex.getMessage(), ex);

        ResponseMessage errorMessages = ResponseMessage.INTERNAL_SERVICE_ERROR;
        ErrorDetailsDto errorDetails = ErrorDetailsDto.setErrorDetails(
                errorMessages.getStatusCode(), "An unexpected error occurred. Please try again later.", path, errorMessages.getCode());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .contentType(MediaType.APPLICATION_JSON)
                .body(errorDetails);
    }
}
