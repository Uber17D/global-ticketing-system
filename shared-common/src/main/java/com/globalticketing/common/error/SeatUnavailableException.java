package com.globalticketing.common.error;

public class SeatUnavailableException extends ConflictException {

    public SeatUnavailableException(String message) {
        super(ErrorCode.SEAT_NOT_AVAILABLE, message);
    }
}
