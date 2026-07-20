package com.globalticketing.booking.repository;

import java.util.UUID;

import com.globalticketing.booking.domain.WaitlistEntryEntity;
import com.globalticketing.booking.domain.WaitlistStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WaitlistEntryRepository extends JpaRepository<WaitlistEntryEntity, UUID> {

    long countByEventIdAndStatus(UUID eventId, WaitlistStatus status);
}
