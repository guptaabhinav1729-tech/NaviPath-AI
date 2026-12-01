package com.navipath.ai.common.exception;

import com.navipath.ai.common.api.RequestIdFilter;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private static final MediaType PROBLEM_JSON_MEDIA_TYPE = MediaType.parseMediaType("application/problem+json");

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetailResponse> handleValidationErrors(MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<ProblemDetailResponse.FieldErrorItem> fieldErrors = new ArrayList<>();
        for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.add(new ProblemDetailResponse.FieldErrorItem(fe.getField(), fe.getDefaultMessage()));
        }

        ProblemDetailResponse response = new ProblemDetailResponse(
                "about:blank",
                "Validation failed",
                HttpStatus.BAD_REQUEST.value(),
                "One or more request fields are invalid.",
                request.getRequestURI(),
                "VALIDATION_ERROR",
                RequestIdFilter.getCurrentRequestId(),
                fieldErrors
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(PROBLEM_JSON_MEDIA_TYPE)
                .body(response);
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ProblemDetailResponse> handleBadRequest(BadRequestException ex, HttpServletRequest request) {
        ProblemDetailResponse response = new ProblemDetailResponse(
                "about:blank",
                "Bad request",
                HttpStatus.BAD_REQUEST.value(),
                ex.getMessage(),
                request.getRequestURI(),
                "BAD_REQUEST",
                RequestIdFilter.getCurrentRequestId(),
                null
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(PROBLEM_JSON_MEDIA_TYPE)
                .body(response);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ProblemDetailResponse> handleNotFound(ResourceNotFoundException ex, HttpServletRequest request) {
        ProblemDetailResponse response = new ProblemDetailResponse(
                "about:blank",
                "Resource not found",
                HttpStatus.NOT_FOUND.value(),
                ex.getMessage(),
                request.getRequestURI(),
                "RESOURCE_NOT_FOUND",
                RequestIdFilter.getCurrentRequestId(),
                null
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .contentType(PROBLEM_JSON_MEDIA_TYPE)
                .body(response);
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ProblemDetailResponse> handleUnauthorized(UnauthorizedException ex, HttpServletRequest request) {
        ProblemDetailResponse response = new ProblemDetailResponse(
                "about:blank",
                "Unauthorized",
                HttpStatus.UNAUTHORIZED.value(),
                ex.getMessage(),
                request.getRequestURI(),
                "UNAUTHORIZED",
                RequestIdFilter.getCurrentRequestId(),
                null
        );
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .contentType(PROBLEM_JSON_MEDIA_TYPE)
                .body(response);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ProblemDetailResponse> handleAuthenticationException(AuthenticationException ex, HttpServletRequest request) {
        ProblemDetailResponse response = new ProblemDetailResponse(
                "about:blank",
                "Unauthorized",
                HttpStatus.UNAUTHORIZED.value(),
                "Authentication is required or credentials are invalid.",
                request.getRequestURI(),
                "UNAUTHORIZED",
                RequestIdFilter.getCurrentRequestId(),
                null
        );
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .contentType(PROBLEM_JSON_MEDIA_TYPE)
                .body(response);
    }

    @ExceptionHandler({ForbiddenException.class, AccessDeniedException.class})
    public ResponseEntity<ProblemDetailResponse> handleForbidden(Exception ex, HttpServletRequest request) {
        ProblemDetailResponse response = new ProblemDetailResponse(
                "about:blank",
                "Forbidden",
                HttpStatus.FORBIDDEN.value(),
                "Access is denied or CSRF validation failed.",
                request.getRequestURI(),
                "FORBIDDEN",
                RequestIdFilter.getCurrentRequestId(),
                null
        );
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .contentType(PROBLEM_JSON_MEDIA_TYPE)
                .body(response);
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ProblemDetailResponse> handleConflict(ConflictException ex, HttpServletRequest request) {
        ProblemDetailResponse response = new ProblemDetailResponse(
                "about:blank",
                "Conflict",
                HttpStatus.CONFLICT.value(),
                ex.getMessage(),
                request.getRequestURI(),
                "CONFLICT",
                RequestIdFilter.getCurrentRequestId(),
                null
        );
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .contentType(PROBLEM_JSON_MEDIA_TYPE)
                .body(response);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ProblemDetailResponse> handleResponseStatus(ResponseStatusException ex, HttpServletRequest request) {
        ProblemDetailResponse response = new ProblemDetailResponse(
                "about:blank",
                ex.getReason() != null ? ex.getReason() : "Request error",
                ex.getStatusCode().value(),
                ex.getReason() != null ? ex.getReason() : "Error processing request",
                request.getRequestURI(),
                "REQUEST_ERROR",
                RequestIdFilter.getCurrentRequestId(),
                null
        );
        return ResponseEntity.status(ex.getStatusCode())
                .contentType(PROBLEM_JSON_MEDIA_TYPE)
                .body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetailResponse> handleGenericException(Exception ex, HttpServletRequest request) {
        log.error("Unhandled server exception at instance: {}", request.getRequestURI(), ex);

        ProblemDetailResponse response = new ProblemDetailResponse(
                "about:blank",
                "Internal Server Error",
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "An unexpected internal error occurred. Please contact support if the issue persists.",
                request.getRequestURI(),
                "INTERNAL_ERROR",
                RequestIdFilter.getCurrentRequestId(),
                null
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .contentType(PROBLEM_JSON_MEDIA_TYPE)
                .body(response);
    }
}
