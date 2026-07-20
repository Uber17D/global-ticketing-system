package com.globalticketing.event.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.globalticketing.common.domain.SeatStatus;
import com.globalticketing.event.domain.SeatEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SeatRepository extends JpaRepository<SeatEntity, UUID> {

    List<SeatEntity> findByEventIdOrderBySeatIndexAsc(UUID eventId);

    Optional<SeatEntity> findByEventIdAndSeatNumber(UUID eventId, String seatNumber);

    long countByEventIdAndStatus(UUID eventId, SeatStatus status);
}
