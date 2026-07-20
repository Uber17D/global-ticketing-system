package com.globalticketing.booking.repository;

import java.util.Optional;
import java.util.UUID;

import com.globalticketing.booking.domain.BookingSeatEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookingSeatRepository extends JpaRepository<BookingSeatEntity, UUID> {

    @Query("""
            select seat
            from BookingSeatEntity seat
            join fetch seat.event event
            where event.id = :eventId and seat.seatNumber = :seatNumber
            """)
    Optional<BookingSeatEntity> findByEventIdAndSeatNumber(
            @Param("eventId") UUID eventId,
            @Param("seatNumber") String seatNumber
    );
}
