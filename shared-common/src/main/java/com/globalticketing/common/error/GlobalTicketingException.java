package com.globalticketing.common.error;

import com.globalticketing.common.validation.ValidationUtils;
import org.springframework.http.HttpStatus;

public class GlobalTicketingException extends RuntimeException {

    private final ErrorCode errorCode;
    private final HttpStatus httpStatus;

    public GlobalTicketingException(ErrorCode errorCode, HttpStatus httpStatus, String message) {
        super(ValidationUtils.requireNonBlank(message, "message"));
        this.errorCode = ValidationUtils.requireNonNull(errorCode, "errorCode");
        this.httpStatus = ValidationUtils.requireNonNull(httpStatus, "httpStatus");
    }

    public GlobalTicketingException(ErrorCode errorCode, HttpStatus httpStatus, String message, Throwable cause) {
        super(ValidationUtils.requireNonBlank(message, "message"), cause);
        this.errorCode = ValidationUtils.requireNonNull(errorCode, "errorCode");
        this.httpStatus = ValidationUtils.requireNonNull(httpStatus, "httpStatus");
    }

    public ErrorCode errorCode() {
        return errorCode;
    }

    public HttpStatus httpStatus() {
        return httpStatus;
    }
}
