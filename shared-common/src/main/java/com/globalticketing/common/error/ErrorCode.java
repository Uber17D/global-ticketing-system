package com.globalticketing.common.error;

public enum ErrorCode {
    BAD_REQUEST("GT-400-000", "Bad Request"),
    VALIDATION_FAILED("GT-400-001", "Validation Failed"),
    UNAUTHORIZED("GT-401-000", "Unauthorized"),
    FORBIDDEN("GT-403-000", "Forbidden"),
    RESOURCE_NOT_FOUND("GT-404-000", "Resource Not Found"),
    CONFLICT("GT-409-000", "Conflict"),
    SEAT_NOT_AVAILABLE("GT-409-001", "Seat Not Available"),
    SEAT_LOCK_FAILED("GT-409-002", "Seat Lock Failed"),
    BOOKING_ALREADY_EXISTS("GT-409-003", "Booking Already Exists"),
    PAYMENT_DECLINED("GT-402-001", "Payment Declined"),
    INFRASTRUCTURE_FAILURE("GT-503-000", "Infrastructure Failure"),
    INTERNAL_ERROR("GT-500-000", "Internal Server Error");

    private final String code;
    private final String defaultTitle;

    ErrorCode(String code, String defaultTitle) {
        this.code = code;
        this.defaultTitle = defaultTitle;
    }

    public String code() {
        return code;
    }

    public String defaultTitle() {
        return defaultTitle;
    }
}
