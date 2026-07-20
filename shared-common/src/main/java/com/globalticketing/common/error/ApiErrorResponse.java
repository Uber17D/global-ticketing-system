package com.globalticketing.common.error;

import java.time.Instant;
import java.util.Map;

import com.globalticketing.common.validation.ValidationUtils;
import org.springframework.http.HttpStatusCode;

public record ApiErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String code,
        String message,
        String correlationId,
        String path,
        Map<String, String> validationErrors
) {

    public ApiErrorResponse {
        ValidationUtils.requireNonNull(timestamp, "timestamp");
        error = ValidationUtils.requireNonBlank(error, "error");
        code = ValidationUtils.requireNonBlank(code, "code");
        message = ValidationUtils.requireNonBlank(message, "message");
        correlationId = ValidationUtils.requireNonBlank(correlationId, "correlationId");
        path = ValidationUtils.requireNonBlank(path, "path");
        validationErrors = validationErrors == null ? Map.of() : Map.copyOf(validationErrors);
    }

    public static ApiErrorResponse of(
            HttpStatusCode status,
            ErrorCode code,
            String message,
            String correlationId,
            String path
    ) {
        return of(status, code, message, correlationId, path, Map.of());
    }

    public static ApiErrorResponse of(
            HttpStatusCode status,
            ErrorCode code,
            String message,
            String correlationId,
            String path,
            Map<String, String> validationErrors
    ) {
        ValidationUtils.requireNonNull(status, "status");
        ValidationUtils.requireNonNull(code, "code");
        return new ApiErrorResponse(
                Instant.now(),
                status.value(),
                code.defaultTitle(),
                code.code(),
                message,
                correlationId,
                path,
                validationErrors
        );
    }
}
