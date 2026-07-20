package com.globalticketing.common.error;

import org.springframework.http.HttpStatus;

public class BadRequestException extends GlobalTicketingException {

    public BadRequestException(String message) {
        super(ErrorCode.BAD_REQUEST, HttpStatus.BAD_REQUEST, message);
    }
}
