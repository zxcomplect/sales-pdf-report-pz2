package com.example.sales.web.error;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException error, HttpServletRequest request) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        error.getBindingResult().getFieldErrors().forEach(fieldError ->
                fieldErrors.put(fieldError.getField(), fieldError.getDefaultMessage())
        );
        return build(HttpStatus.BAD_REQUEST, "Помилка валідації", "Некоректні вхідні дані", request.getRequestURI(), fieldErrors);
    }

    @ExceptionHandler({BadRequestException.class, IllegalArgumentException.class, MethodArgumentTypeMismatchException.class, ConstraintViolationException.class})
    public ResponseEntity<ApiError> handleBadRequest(Exception error, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, "Bad Request", error.getMessage(), request.getRequestURI(), Map.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpected(Exception error, HttpServletRequest request) {
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error", error.getMessage(), request.getRequestURI(), Map.of());
    }

    private ResponseEntity<ApiError> build(HttpStatus status,
                                           String error,
                                           String message,
                                           String path,
                                           Map<String, String> fieldErrors) {
        return ResponseEntity.status(status).body(new ApiError(
                LocalDateTime.now(),
                status.value(),
                error,
                message,
                path,
                fieldErrors
        ));
    }
}
