package com.globalticketing.event.application;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.globalticketing.common.error.ResourceNotFoundException;
import com.globalticketing.event.domain.EventEntity;
import com.globalticketing.event.domain.SeatEntity;
import com.globalticketing.event.dto.EventAvailabilityResponse;
import com.globalticketing.event.dto.EventDetailResponse;
import com.globalticketing.event.dto.EventPageResponse;
import com.globalticketing.event.dto.EventSearchRequest;
import com.globalticketing.event.dto.EventSummaryResponse;
import com.globalticketing.event.mapper.EventMapper;
import com.globalticketing.event.metrics.EventMetrics;
import com.globalticketing.event.repository.EventRepository;
import com.globalticketing.event.repository.EventSpecifications;
import com.globalticketing.event.repository.SeatRepository;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class EventCatalogService {

    private final EventRepository eventRepository;
    private final SeatRepository seatRepository;
    private final SeatAvailabilityReader seatAvailabilityReader;
    private final EventMapper eventMapper;
    private final EventMetrics eventMetrics;

    public EventCatalogService(
            EventRepository eventRepository,
            SeatRepository seatRepository,
            SeatAvailabilityReader seatAvailabilityReader,
            EventMapper eventMapper,
            EventMetrics eventMetrics
    ) {
        this.eventRepository = eventRepository;
        this.seatRepository = seatRepository;
        this.seatAvailabilityReader = seatAvailabilityReader;
        this.eventMapper = eventMapper;
        this.eventMetrics = eventMetrics;
    }

    public EventPageResponse<EventSummaryResponse> findEvents(EventSearchRequest request) {
        EventSearchRequest normalizedRequest = request.normalized();
        Page<EventSummaryResponse> events = eventRepository
                .findAll(EventSpecifications.from(normalizedRequest), normalizedRequest.toPageable())
                .map(eventMapper::toSummary);
        eventMetrics.incrementCatalogRequests();
        return EventPageResponse.from(events);
    }

    public EventDetailResponse getEvent(UUID eventId) {
        return eventMapper.toDetail(findEvent(eventId));
    }

    public EventAvailabilityResponse getAvailability(UUID eventId) {
        return eventMetrics.recordAvailabilityLookup(() -> {
            EventEntity event = findEvent(eventId);
            List<SeatEntity> seats = seatRepository.findByEventIdOrderBySeatIndexAsc(eventId);
            Map<String, SeatRuntimeAvailability> runtimeAvailability = seatAvailabilityReader.read(eventId, seats);
            return eventMapper.toAvailability(event, seats, runtimeAvailability);
        });
    }

    private EventEntity findEvent(UUID eventId) {
        return eventRepository.findById(eventId)
                .orElseThrow(() -> ResourceNotFoundException.forId("Event", eventId));
    }
}
