package com.globalticketing.event.mapper;

import java.util.List;
import java.util.Map;

import com.globalticketing.common.domain.Money;
import com.globalticketing.common.domain.SeatStatus;
import com.globalticketing.event.application.SeatRuntimeAvailability;
import com.globalticketing.event.domain.EventEntity;
import com.globalticketing.event.domain.SeatEntity;
import com.globalticketing.event.dto.EventAvailabilityResponse;
import com.globalticketing.event.dto.EventDetailResponse;
import com.globalticketing.event.dto.EventSummaryResponse;
import com.globalticketing.event.dto.SeatAvailabilityResponse;
import org.springframework.stereotype.Component;

@Component
public class EventMapper {

    public EventSummaryResponse toSummary(EventEntity event) {
        return new EventSummaryResponse(
                event.getId(),
                event.getName(),
                event.getVenueName(),
                event.getCity(),
                event.getCountry(),
                event.getCategory(),
                event.getStartsAt(),
                event.getStatus(),
                event.getTotalSeats(),
                Money.of(event.getBasePriceAmount(), event.getCurrency())
        );
    }

    public EventDetailResponse toDetail(EventEntity event) {
        return new EventDetailResponse(
                event.getId(),
                event.getName(),
                event.getDescription(),
                event.getVenueName(),
                event.getCity(),
                event.getCountry(),
                event.getCategory(),
                event.getTimezone(),
                event.getStartsAt(),
                event.getEndsAt(),
                event.getStatus(),
                event.getTotalSeats(),
                Money.of(event.getBasePriceAmount(), event.getCurrency())
        );
    }

    public EventAvailabilityResponse toAvailability(
            EventEntity event,
            List<SeatEntity> seats,
            Map<String, SeatRuntimeAvailability> runtimeAvailability
    ) {
        List<SeatAvailabilityResponse> seatResponses = seats.stream()
                .map(seat -> toSeatAvailability(seat, runtimeAvailability.getOrDefault(
                        seat.getSeatNumber(),
                        SeatRuntimeAvailability.available()
                )))
                .toList();
        int bookedSeats = (int) seatResponses.stream().filter(seat -> seat.status() == SeatStatus.BOOKED).count();
        int lockedSeats = (int) seatResponses.stream().filter(seat -> seat.status() == SeatStatus.LOCKED).count();
        int availableSeats = (int) seatResponses.stream().filter(seat -> seat.status() == SeatStatus.AVAILABLE).count();
        return new EventAvailabilityResponse(
                event.getId(),
                seats.size(),
                availableSeats,
                lockedSeats,
                bookedSeats,
                seatResponses
        );
    }

    private SeatAvailabilityResponse toSeatAvailability(SeatEntity seat, SeatRuntimeAvailability runtimeAvailability) {
        SeatStatus status = resolveStatus(seat, runtimeAvailability);
        return new SeatAvailabilityResponse(
                seat.getSeatNumber(),
                seat.getSeatIndex(),
                seat.getSectionName(),
                seat.getRowLabel(),
                status,
                Money.of(seat.getPriceAmount(), seat.getCurrency())
        );
    }

    private SeatStatus resolveStatus(SeatEntity seat, SeatRuntimeAvailability runtimeAvailability) {
        if (runtimeAvailability.booked() || seat.getStatus() == SeatStatus.BOOKED) {
            return SeatStatus.BOOKED;
        }
        if (runtimeAvailability.locked()) {
            return SeatStatus.LOCKED;
        }
        return seat.getStatus();
    }
}
