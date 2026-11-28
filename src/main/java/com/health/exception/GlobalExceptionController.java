package com.health.exception;

import java.util.Arrays;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.health.config.EndPointUrlConstants;
import com.health.constants.AppConstants;
import com.health.constants.ResponseMessage;
import com.health.util.CurrentUserUtils;

import io.sentry.Sentry;
import io.sentry.SentryEvent;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

/**
 * Global exception handler for handling application-wide exceptions.
 * This class captures and processes different types of exceptions,
 * logs them, and sends relevant error responses to the client.
 */
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionController extends ResponseEntityExceptionHandler {

    private final GlobalExceptionService globalExceptionService;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionController.class);

    /**
     * Handles validation errors for DTO fields (400).
     */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        String path = request.getDescription(false);
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));

        ResponseMessage errorMessages = ResponseMessage.BAD_CLIENT_REQUEST;
        ErrorDetailsDto errorDetails = ErrorDetailsDto.setErrorDetails(
                errorMessages.getStatusCode(), message, path, errorMessages.getCode()
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_JSON)
                .body(errorDetails);
    }

    /**
     * Handles invalid JSON request errors (400).
     */
    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        String path = request.getDescription(false);
        String message = "Invalid JSON request.";

        ResponseMessage errorMessages = ResponseMessage.BAD_CLIENT_REQUEST;
        ErrorDetailsDto errorDetails = ErrorDetailsDto.setErrorDetails(
                errorMessages.getStatusCode(), message, path, errorMessages.getCode()
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_JSON)
                .body(errorDetails);
    }

    /**
     * Handles custom application exceptions (GlobalException).
     */
    @ExceptionHandler(GlobalException.class)
    public ResponseEntity<ErrorDetailsDto> handleCustomException(GlobalException ex, WebRequest request) {
        String path = request.getDescription(false);
        ErrorDetailsDto errorDetails = globalExceptionService.getErrorDetails(ex, path);

        //logger.error("Business exception at [{}]: {}", path, ex.getMessage(), ex);

        return ResponseEntity.status(errorDetails.getHttpStatusCode())
                .contentType(MediaType.APPLICATION_JSON)
                .body(errorDetails);
    }

    /**
     * Handles validation-related exceptions like IllegalArgumentException.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorDetailsDto> handleIllegalArgumentException(IllegalArgumentException ex, WebRequest request) {
        String path = request.getDescription(false);
        ResponseMessage errorMessages = ResponseMessage.BAD_CLIENT_REQUEST;

        ErrorDetailsDto errorDetails = ErrorDetailsDto.setErrorDetails(
                errorMessages.getStatusCode(), ex.getMessage(), path, errorMessages.getCode()
        );

        log.warn("Validation error at [{}]: {}", path, ex.getMessage());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_JSON)
                .body(errorDetails);
    }

    /**
     * Handles access denied exceptions (e.g., unauthorized access attempts).
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorDetailsDto> handleAccessDeniedException(AccessDeniedException ex, WebRequest request) {
        String path = request.getDescription(false);
        HttpServletRequest servletRequest = ((ServletWebRequest) request).getRequest();
        ResponseMessage errorMessages = ResponseMessage.UNAUTHORIZED;

        ErrorDetailsDto errorDetails = ErrorDetailsDto.setErrorDetails(
                errorMessages.getStatusCode(), errorMessages.getMessage(), path, errorMessages.getCode()
        );
        
        log.error("Access Denied at [{}]: {}", path, ex.getMessage(), ex);
        
        sentryLogs(servletRequest, ex);

        return ResponseEntity.status(errorDetails.getHttpStatusCode())
                .contentType(MediaType.APPLICATION_JSON)
                .body(errorDetails);
    }

    /**
     * Handles resource not found errors (404).
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorDetailsDto> handleResourceNotFoundException(ResourceNotFoundException ex, WebRequest request) {
        String path = request.getDescription(false);
        ResponseMessage errorMessages = ResponseMessage.RESOURCE_NOT_FOUND;

        ErrorDetailsDto errorDetails = ErrorDetailsDto.setErrorDetails(
                errorMessages.getStatusCode(), ex.getMessage(), path, errorMessages.getCode()
        );

        log.warn("Resource not found at [{}]: {}", path, ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .contentType(MediaType.APPLICATION_JSON)
                .body(errorDetails);
    }

    /**
     * Handles too many requests errors (429).
     */
    @ExceptionHandler(TooManyRequestsException.class)
    public ResponseEntity<ErrorDetailsDto> handleTooManyRequestsException(TooManyRequestsException ex, WebRequest request) {
        String path = request.getDescription(false);
        ResponseMessage errorMessages = ResponseMessage.TOO_MANY_REQUESTS;

        ErrorDetailsDto errorDetails = ErrorDetailsDto.setErrorDetails(
                errorMessages.getStatusCode(), "Too many requests. Please try again later.", path, errorMessages.getCode()
        );

        log.warn("Too many requests at [{}]: {}", path, ex.getMessage());
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .contentType(MediaType.APPLICATION_JSON)
                .body(errorDetails);
    }
    
    /**
     * Handles Multipart file errors (e.g., missing multipart/form-data request).
     */
    @ExceptionHandler(MultipartException.class)
    public ResponseEntity<ErrorDetailsDto> handleMultipartException(MultipartException ex, WebRequest request) {
        String path = request.getDescription(false);
        HttpServletRequest servletRequest = ((ServletWebRequest) request).getRequest();

        ErrorDetailsDto errorDetails = ErrorDetailsDto.setErrorDetails(
                HttpStatus.BAD_REQUEST.value(),
                "File upload failed: ensure you are sending multipart/form-data with a valid file.",
                path,
                ResponseMessage.BAD_CLIENT_REQUEST.getCode()
        );

        log.error("Multipart request error at [{}]: {}", path, ex.getMessage(), ex);

        sentryLogs(servletRequest, ex);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_JSON)
                .body(errorDetails);
    }
    
    /**
     * Handles unexpected system errors (500).
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDetailsDto> handleGenericExceptions(Exception ex, WebRequest request) {
        String path = request.getDescription(false);
        HttpServletRequest servletRequest = ((ServletWebRequest) request).getRequest();

        ResponseMessage errorMessages = ResponseMessage.INTERNAL_SERVICE_ERROR;
        ErrorDetailsDto errorDetails = ErrorDetailsDto.setErrorDetails(
                HttpStatus.INTERNAL_SERVER_ERROR.value(), 
                "An unexpected error occurred. Please try again later.",
                path, 
                errorMessages.getCode()
        );

        log.error("Unexpected error at [{}]: {}", path, ex.getMessage(), ex);

        sentryLogs(servletRequest, ex);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .contentType(MediaType.APPLICATION_JSON)
                .body(errorDetails);
    }

    /**
     * Logs exception details to Sentry.
     */
    private void sentryLogs(HttpServletRequest request, Exception e) {
        String fullUrl = request.getRequestURL().toString();

        if (fullUrl.startsWith(AppConstants.BACK_PROD_URL)) { 
            // Uncomment after authentication is fully set up; otherwise, it may cause a NullPointerException.
            // Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            // String userLoginId= authentication.getName();
            // String partyId = userLoginService.getPartyIdByEmail(userLoginId);

            // Dummy value; replace it with actual logic
            SentryEvent event = new SentryEvent();
        	String path = request.getRequestURI();
            if (!isAnonymousEndpoint(path)) {
                event.setTag("partyId", CurrentUserUtils.getPartyId());
            }
            event.setThrowable(e);
            Sentry.captureEvent(event);
            Sentry.flush(3000);
        }
    }
    
    private boolean isAnonymousEndpoint(String path) {
        return Arrays.stream(EndPointUrlConstants.ANONYMOUS_ENDPOINTS)
                     .anyMatch(pattern -> pathMatcher.match(pattern, path));
    }
}
