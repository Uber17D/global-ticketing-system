package com.globalticketing.event.application;

public record SeatRuntimeAvailability(boolean booked, boolean locked) {

    public static SeatRuntimeAvailability available() {
        return new SeatRuntimeAvailability(false, false);
    }
}
