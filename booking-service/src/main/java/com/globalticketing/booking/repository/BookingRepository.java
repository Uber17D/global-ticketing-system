package com.globalticketing.booking.repository;

import java.util.Optional;
import java.util.UUID;

import com.globalticketing.booking.domain.BookingEntity;
import com.globalticketing.common.domain.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<BookingEntity, UUID> {

    Optional<BookingEntity> findByEventIdAndSeatIdAndStatus(UUID eventId, String seatId, BookingStatus status);
}
