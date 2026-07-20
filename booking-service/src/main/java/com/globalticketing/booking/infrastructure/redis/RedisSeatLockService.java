package com.globalticketing.booking.infrastructure.redis;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.globalticketing.booking.application.SeatLockOutcome;
import com.globalticketing.booking.application.SeatLockResult;
import com.globalticketing.booking.application.SeatLockService;
import com.globalticketing.booking.domain.BookingSeatEntity;
import com.globalticketing.common.error.ErrorCode;
import com.globalticketing.common.error.GlobalTicketingException;
import com.globalticketing.common.redis.RedisKeys;
import com.globalticketing.common.redis.RedisPolicy;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class RedisSeatLockService implements SeatLockService {

    private static final RedisScript<String> LOCK_SCRIPT = RedisScript.of("""
            local booked = redis.call('GETBIT', KEYS[1], ARGV[1])
            if booked == 1 then
              return 'ALREADY_BOOKED'
            end
            if redis.call('EXISTS', KEYS[2]) == 1 then
              return 'ALREADY_LOCKED'
            end
            redis.call('PSETEX', KEYS[2], ARGV[2], ARGV[3])
            return 'LOCKED'
            """, String.class);

    private static final RedisScript<String> RESERVE_FOR_BOOKING_SCRIPT = RedisScript.of("""
            local booked = redis.call('GETBIT', KEYS[1], ARGV[1])
            if booked == 1 then
              return 'ALREADY_BOOKED'
            end
            local current = redis.call('GET', KEYS[2])
            if not current then
              redis.call('PSETEX', KEYS[2], ARGV[2], ARGV[4])
              return 'LOCKED'
            end
            if current == ARGV[3] or current == ARGV[4] then
              redis.call('PSETEX', KEYS[2], ARGV[2], ARGV[4])
              return 'LOCKED'
            end
            return 'LOCK_NOT_OWNED'
            """, String.class);

    private static final RedisScript<String> CONFIRM_BOOKING_SCRIPT = RedisScript.of("""
            local booked = redis.call('GETBIT', KEYS[1], ARGV[1])
            if booked == 1 then
              return 'ALREADY_BOOKED'
            end
            local current = redis.call('GET', KEYS[2])
            if current ~= ARGV[2] then
              return 'LOCK_NOT_OWNED'
            end
            redis.call('SETBIT', KEYS[1], ARGV[1], 1)
            redis.call('DEL', KEYS[2])
            return 'LOCKED'
            """, String.class);

    private static final RedisScript<String> RELEASE_BOOKING_SCRIPT = RedisScript.of("""
            redis.call('SETBIT', KEYS[1], ARGV[1], 0)
            local current = redis.call('GET', KEYS[2])
            if current == ARGV[2] then
              redis.call('DEL', KEYS[2])
            end
            return 'LOCKED'
            """, String.class);

    private final StringRedisTemplate redisTemplate;

    public RedisSeatLockService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public SeatLockResult lockSeat(BookingSeatEntity seat, UUID userId) {
        String lockToken = "seat-lock:%s:%s".formatted(userId, UUID.randomUUID());
        SeatLockOutcome outcome = execute(
                LOCK_SCRIPT,
                seat,
                Long.toString(seat.getSeatIndex()),
                Long.toString(RedisPolicy.SEAT_LOCK_TTL.toMillis()),
                lockToken
        );
        return new SeatLockResult(outcome, outcome == SeatLockOutcome.LOCKED ? lockToken : null, expiresAt());
    }

    @Override
    public SeatLockResult reserveForBooking(BookingSeatEntity seat, UUID bookingId, String existingLockToken) {
        String suppliedToken = existingLockToken == null ? "" : existingLockToken.trim();
        String bookingLockValue = bookingId.toString();
        SeatLockOutcome outcome = execute(
                RESERVE_FOR_BOOKING_SCRIPT,
                seat,
                Long.toString(seat.getSeatIndex()),
                Long.toString(RedisPolicy.SEAT_LOCK_TTL.toMillis()),
                suppliedToken,
                bookingLockValue
        );
        return new SeatLockResult(outcome, outcome == SeatLockOutcome.LOCKED ? bookingLockValue : null, expiresAt());
    }

    @Override
    public boolean confirmBooking(BookingSeatEntity seat, UUID bookingId) {
        SeatLockOutcome outcome = execute(
                CONFIRM_BOOKING_SCRIPT,
                seat,
                Long.toString(seat.getSeatIndex()),
                bookingId.toString()
        );
        return outcome == SeatLockOutcome.LOCKED || outcome == SeatLockOutcome.ALREADY_BOOKED;
    }

    @Override
    public void releaseBooking(BookingSeatEntity seat, UUID bookingId) {
        execute(
                RELEASE_BOOKING_SCRIPT,
                seat,
                Long.toString(seat.getSeatIndex()),
                bookingId.toString()
        );
    }

    private SeatLockOutcome execute(RedisScript<String> script, BookingSeatEntity seat, String... args) {
        try {
            String bitmapKey = RedisKeys.eventBitmap(seat.getEvent().getId());
            String lockKey = RedisKeys.seatLock(seat.getEvent().getId(), seat.getSeatNumber());
            String result = redisTemplate.execute(script, List.of(bitmapKey, lockKey), (Object[]) args);
            return SeatLockOutcome.valueOf(result);
        } catch (DataAccessException exception) {
            throw new GlobalTicketingException(
                    ErrorCode.INFRASTRUCTURE_FAILURE,
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Seat lock cache unavailable",
                    exception
            );
        }
    }

    private Instant expiresAt() {
        return Instant.now().plus(RedisPolicy.SEAT_LOCK_TTL);
    }
}
