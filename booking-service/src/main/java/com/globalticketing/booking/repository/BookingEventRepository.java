package com.globalticketing.booking.repository;

import java.util.UUID;

import com.globalticketing.booking.domain.BookingEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingEventRepository extends JpaRepository<BookingEventEntity, UUID> {
}
