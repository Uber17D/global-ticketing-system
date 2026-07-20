package com.globalticketing.common.error;

import org.springframework.http.HttpStatus;

public class PaymentDeclinedException extends GlobalTicketingException {

    public PaymentDeclinedException(String message) {
        super(ErrorCode.PAYMENT_DECLINED, HttpStatus.PAYMENT_REQUIRED, message);
    }
}
