package com.example.library;

import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

public final class LibraryExceptions {
    private LibraryExceptions() {
    }

    public static final class ResourceNotFoundException extends RuntimeException {
        public ResourceNotFoundException(String message) {
            super(message);
        }
    }

    public static final class ConflictException extends RuntimeException {
        public ConflictException(String message) {
            super(message);
        }
    }

    public static final class BadRequestException extends RuntimeException {
        public BadRequestException(String message) {
            super(message);
        }
    }

    public record ApiErrorResponse(
            Instant timestamp,
            int status,
            String error,
            String message,
            String path) {
    }

    @RestControllerAdvice
    public static class GlobalApiExceptionHandler {
        @ExceptionHandler(ResourceNotFoundException.class)
        public ResponseEntity<ApiErrorResponse> handleNotFound(
                ResourceNotFoundException ex,
                HttpServletRequest request) {
            return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
        }

        @ExceptionHandler(ConflictException.class)
        public ResponseEntity<ApiErrorResponse> handleConflict(
                ConflictException ex,
                HttpServletRequest request) {
            return build(HttpStatus.CONFLICT, ex.getMessage(), request);
        }

        @ExceptionHandler({
            BadRequestException.class,
            MethodArgumentNotValidException.class,
            MethodArgumentTypeMismatchException.class
        })
        public ResponseEntity<ApiErrorResponse> handleBadRequest(
                Exception ex,
                HttpServletRequest request) {
            return build(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
        }

        @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
        public ResponseEntity<ApiErrorResponse> handleMethodNotAllowed(
                HttpRequestMethodNotSupportedException ex,
                HttpServletRequest request) {
            return build(HttpStatus.METHOD_NOT_ALLOWED, ex.getMessage(), request);
        }

        private ResponseEntity<ApiErrorResponse> build(
                HttpStatus status,
                String message,
                HttpServletRequest request) {
            return ResponseEntity.status(status)
                    .body(new ApiErrorResponse(
                            Instant.now(),
                            status.value(),
                            status.getReasonPhrase(),
                            message,
                            request.getRequestURI()));
        }
    }
}
