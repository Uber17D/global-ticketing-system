package com.globalticketing.booking.application;

import java.util.UUID;

import com.globalticketing.booking.domain.BookingSeatEntity;

public interface SeatLockService {

    SeatLockResult lockSeat(BookingSeatEntity seat, UUID userId);

    SeatLockResult reserveForBooking(BookingSeatEntity seat, UUID bookingId, String existingLockToken);

    boolean confirmBooking(BookingSeatEntity seat, UUID bookingId);

    void releaseBooking(BookingSeatEntity seat, UUID bookingId);
}
