package com.globalticketing.common.event;

public final class EventTypes {

    public static final String BOOKING_REQUESTED = "booking.requested";
    public static final String BOOKING_CONFIRMED = "booking.confirmed";
    public static final String BOOKING_CANCELLED = "booking.cancelled";
    public static final String PAYMENT_SUCCESS = "payment.success";
    public static final String PAYMENT_FAILED = "payment.failed";

    private EventTypes() {
    }
}
