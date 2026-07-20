package com.globalticketing.event.controller;

import java.util.UUID;

import com.globalticketing.event.application.EventCatalogService;
import com.globalticketing.event.dto.EventAvailabilityResponse;
import com.globalticketing.event.dto.EventDetailResponse;
import com.globalticketing.event.dto.EventPageResponse;
import com.globalticketing.event.dto.EventSearchRequest;
import com.globalticketing.event.dto.EventSummaryResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/events")
@Tag(name = "Events", description = "Event catalog and seat availability APIs")
public class EventController {

    private final EventCatalogService eventCatalogService;

    public EventController(EventCatalogService eventCatalogService) {
        this.eventCatalogService = eventCatalogService;
    }

    @GetMapping
    @Operation(summary = "List events", description = "Returns a paginated list of scheduled events.")
    public EventPageResponse<EventSummaryResponse> getEvents(@Valid @ModelAttribute EventSearchRequest request) {
        return eventCatalogService.findEvents(request);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get event", description = "Returns detailed event catalog information.")
    public EventDetailResponse getEvent(@PathVariable UUID id) {
        return eventCatalogService.getEvent(id);
    }

    @GetMapping("/{id}/availability")
    @Operation(summary = "Get event availability", description = "Returns seat availability from Redis bitmap and lock state.")
    public EventAvailabilityResponse getAvailability(@PathVariable UUID id) {
        return eventCatalogService.getAvailability(id);
    }
}
