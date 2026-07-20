package com.globalticketing.common.error;

import org.springframework.http.HttpStatus;

public class ConflictException extends GlobalTicketingException {

    public ConflictException(ErrorCode errorCode, String message) {
        super(errorCode, HttpStatus.CONFLICT, message);
    }

    public ConflictException(String message) {
        this(ErrorCode.CONFLICT, message);
    }
}
