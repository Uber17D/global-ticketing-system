package com.globalticketing.common.web;

import java.util.LinkedHashMap;
import java.util.Map;

import com.globalticketing.common.error.ApiErrorResponse;
import com.globalticketing.common.error.ErrorCode;
import com.globalticketing.common.error.GlobalTicketingException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(GlobalTicketingException.class)
    ResponseEntity<ApiErrorResponse> handleGlobalTicketingException(
            GlobalTicketingException exception,
            HttpServletRequest request
    ) {
        log.warn("Handled application exception: {}", exception.getMessage());
        return ResponseEntity.status(exception.httpStatus())
                .body(ApiErrorResponse.of(
                        exception.httpStatus(),
                        exception.errorCode(),
                        exception.getMessage(),
                        CorrelationId.currentOrNew(),
                        request.getRequestURI()
                ));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiErrorResponse> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception,
            HttpServletRequest request
    ) {
        Map<String, String> validationErrors = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors().forEach(error ->
                validationErrors.put(error.getField(), error.getDefaultMessage())
        );
        exception.getBindingResult().getGlobalErrors().forEach(error ->
                validationErrors.put(error.getObjectName(), error.getDefaultMessage())
        );
        return validationFailure(request, validationErrors);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    ResponseEntity<ApiErrorResponse> handleConstraintViolation(
            ConstraintViolationException exception,
            HttpServletRequest request
    ) {
        Map<String, String> validationErrors = new LinkedHashMap<>();
        exception.getConstraintViolations().forEach(violation ->
                validationErrors.put(violation.getPropertyPath().toString(), violation.getMessage())
        );
        return validationFailure(request, validationErrors);
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiErrorResponse> handleUnhandledException(Exception exception, HttpServletRequest request) {
        log.error("Unhandled application exception", exception);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiErrorResponse.of(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        ErrorCode.INTERNAL_ERROR,
                        "Unexpected server error",
                        CorrelationId.currentOrNew(),
                        request.getRequestURI()
                ));
    }

    private ResponseEntity<ApiErrorResponse> validationFailure(
            HttpServletRequest request,
            Map<String, String> validationErrors
    ) {
        return ResponseEntity.badRequest()
                .body(ApiErrorResponse.of(
                        HttpStatus.BAD_REQUEST,
                        ErrorCode.VALIDATION_FAILED,
                        "Request validation failed",
                        CorrelationId.currentOrNew(),
                        request.getRequestURI(),
                        validationErrors
                ));
    }
}
