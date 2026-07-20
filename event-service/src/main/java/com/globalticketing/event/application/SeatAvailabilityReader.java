package com.globalticketing.event.application;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.globalticketing.event.domain.SeatEntity;

public interface SeatAvailabilityReader {

    Map<String, SeatRuntimeAvailability> read(UUID eventId, List<SeatEntity> seats);
}
