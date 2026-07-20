package com.globalticketing.booking.mapper;

import java.time.Instant;
import java.util.UUID;

import com.globalticketing.booking.domain.BookingEntity;
import com.globalticketing.booking.domain.WaitlistEntryEntity;
import com.globalticketing.booking.dto.BookSeatResponse;
import com.globalticketing.booking.dto.BookingResponse;
import com.globalticketing.booking.dto.CancelBookingResponse;
import com.globalticketing.booking.dto.WaitlistResponse;
import com.globalticketing.common.domain.BookingStatus;
import com.globalticketing.common.domain.Money;
import org.springframework.stereotype.Component;

@Component
public class BookingMapper {

    public BookSeatResponse toBookSeatResponse(
            UUID bookingId,
            UUID paymentId,
            UUID eventId,
            String seatId,
            UUID userId,
            Money amount,
            Instant requestedAt
    ) {
        return new BookSeatResponse(
                bookingId,
                paymentId,
                eventId,
                seatId,
                userId,
                BookingStatus.REQUESTED,
                amount,
                requestedAt,
                "Booking request accepted and will be confirmed asynchronously."
        );
    }

    public BookingResponse toBookingResponse(BookingEntity booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getEventId(),
                booking.getSeatId(),
                booking.getUserId(),
                booking.getPaymentId(),
                booking.getStatus(),
                booking.getMoney(),
                booking.getRequestedAt(),
                booking.getConfirmedAt(),
                booking.getCancelledAt(),
                booking.getExpiresAt(),
                booking.getFailureReason(),
                booking.getCancellationReason()
        );
    }

    public CancelBookingResponse toCancelBookingResponse(BookingEntity booking) {
        return new CancelBookingResponse(
                booking.getId(),
                booking.getEventId(),
                booking.getSeatId(),
                booking.getStatus(),
                booking.getCancelledAt()
        );
    }

    public WaitlistResponse toWaitlistResponse(WaitlistEntryEntity entry) {
        return new WaitlistResponse(
                entry.getId(),
                entry.getEventId(),
                entry.getUserId(),
                entry.getRequestedSeatId(),
                entry.getPosition(),
                entry.getStatus(),
                entry.getRequestedAt()
        );
    }
}
