package com.globalticketing.event.application;

import java.util.UUID;

import com.globalticketing.common.domain.SeatStatus;
import com.globalticketing.common.error.ResourceNotFoundException;
import com.globalticketing.event.domain.EventEntity;
import com.globalticketing.event.domain.EventStatus;
import com.globalticketing.event.domain.SeatEntity;
import com.globalticketing.event.repository.EventRepository;
import com.globalticketing.event.repository.SeatRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SeatInventoryService {

    private static final Logger log = LoggerFactory.getLogger(SeatInventoryService.class);

    private final EventRepository eventRepository;
    private final SeatRepository seatRepository;

    public SeatInventoryService(EventRepository eventRepository, SeatRepository seatRepository) {
        this.eventRepository = eventRepository;
        this.seatRepository = seatRepository;
    }

    @Transactional
    public void markSeatBooked(UUID eventId, String seatNumber) {
        SeatEntity seat = findSeat(eventId, seatNumber);
        seat.markBooked();
        updateEventSelloutState(eventId);
        log.info("Marked seat {} for event {} as booked", seatNumber, eventId);
    }

    @Transactional
    public void markSeatAvailable(UUID eventId, String seatNumber) {
        SeatEntity seat = findSeat(eventId, seatNumber);
        seat.markAvailable();
        updateEventSelloutState(eventId);
        log.info("Marked seat {} for event {} as available", seatNumber, eventId);
    }

    private SeatEntity findSeat(UUID eventId, String seatNumber) {
        return seatRepository.findByEventIdAndSeatNumber(eventId, seatNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Seat " + seatNumber + " not found for event " + eventId
                ));
    }

    private void updateEventSelloutState(UUID eventId) {
        EventEntity event = eventRepository.findById(eventId)
                .orElseThrow(() -> ResourceNotFoundException.forId("Event", eventId));
        long bookedSeats = seatRepository.countByEventIdAndStatus(eventId, SeatStatus.BOOKED);
        if (bookedSeats >= event.getTotalSeats()) {
            event.changeStatus(EventStatus.SOLD_OUT);
        } else if (event.getStatus() == EventStatus.SOLD_OUT) {
            event.changeStatus(EventStatus.SCHEDULED);
        }
    }
}
