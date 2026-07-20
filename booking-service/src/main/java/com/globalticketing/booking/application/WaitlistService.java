package com.globalticketing.booking.application;

import java.time.Instant;

import com.globalticketing.booking.domain.WaitlistEntryEntity;
import com.globalticketing.booking.dto.WaitlistRequest;
import com.globalticketing.booking.dto.WaitlistResponse;
import com.globalticketing.booking.mapper.BookingMapper;
import com.globalticketing.booking.repository.BookingEventRepository;
import com.globalticketing.booking.repository.WaitlistEntryRepository;
import com.globalticketing.common.error.ErrorCode;
import com.globalticketing.common.error.GlobalTicketingException;
import com.globalticketing.common.error.ResourceNotFoundException;
import com.globalticketing.common.redis.RedisKeys;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WaitlistService {

    private final BookingEventRepository eventRepository;
    private final WaitlistEntryRepository waitlistRepository;
    private final StringRedisTemplate redisTemplate;
    private final BookingMapper bookingMapper;

    public WaitlistService(
            BookingEventRepository eventRepository,
            WaitlistEntryRepository waitlistRepository,
            StringRedisTemplate redisTemplate,
            BookingMapper bookingMapper
    ) {
        this.eventRepository = eventRepository;
        this.waitlistRepository = waitlistRepository;
        this.redisTemplate = redisTemplate;
        this.bookingMapper = bookingMapper;
    }

    @Transactional
    public WaitlistResponse join(WaitlistRequest request) {
        if (!eventRepository.existsById(request.eventId())) {
            throw ResourceNotFoundException.forId("Event", request.eventId());
        }
        long position = pushToRedisWaitlist(request);
        WaitlistEntryEntity entry = WaitlistEntryEntity.builder()
                .eventId(request.eventId())
                .userId(request.userId())
                .requestedSeatId(request.requestedSeatId())
                .position(position)
                .requestedAt(Instant.now())
                .build();
        return bookingMapper.toWaitlistResponse(waitlistRepository.save(entry));
    }

    private long pushToRedisWaitlist(WaitlistRequest request) {
        try {
            String value = "%s:%s".formatted(request.userId(), Instant.now());
            Long position = redisTemplate.opsForList().rightPush(RedisKeys.waitlist(request.eventId()), value);
            return position == null ? 1L : position;
        } catch (DataAccessException exception) {
            throw new GlobalTicketingException(
                    ErrorCode.INFRASTRUCTURE_FAILURE,
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Waitlist cache unavailable",
                    exception
            );
        }
    }
}
