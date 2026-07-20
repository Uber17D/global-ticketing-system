package com.globalticketing.event.infrastructure.redis;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.globalticketing.common.error.ErrorCode;
import com.globalticketing.common.error.GlobalTicketingException;
import com.globalticketing.common.redis.RedisKeys;
import com.globalticketing.event.application.SeatAvailabilityReader;
import com.globalticketing.event.application.SeatRuntimeAvailability;
import com.globalticketing.event.domain.SeatEntity;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class RedisSeatAvailabilityReader implements SeatAvailabilityReader {

    private final StringRedisTemplate redisTemplate;

    public RedisSeatAvailabilityReader(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public Map<String, SeatRuntimeAvailability> read(UUID eventId, List<SeatEntity> seats) {
        if (seats.isEmpty()) {
            return Map.of();
        }
        try {
            List<Object> pipelineResults = redisTemplate.executePipelined(new SeatAvailabilityPipeline(eventId, seats));
            return toAvailabilityMap(seats, pipelineResults);
        } catch (DataAccessException exception) {
            throw new GlobalTicketingException(
                    ErrorCode.INFRASTRUCTURE_FAILURE,
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Seat availability cache unavailable",
                    exception
            );
        }
    }

    private Map<String, SeatRuntimeAvailability> toAvailabilityMap(List<SeatEntity> seats, List<Object> pipelineResults) {
        int seatCount = seats.size();
        Map<String, SeatRuntimeAvailability> result = new HashMap<>(seatCount);
        for (int index = 0; index < seatCount; index++) {
            boolean booked = Boolean.TRUE.equals(pipelineResults.get(index));
            boolean locked = Boolean.TRUE.equals(pipelineResults.get(index + seatCount));
            result.put(seats.get(index).getSeatNumber(), new SeatRuntimeAvailability(booked, locked));
        }
        return result;
    }

    private static final class SeatAvailabilityPipeline implements RedisCallback<Object> {
        private final UUID eventId;
        private final List<SeatEntity> seats;

        private SeatAvailabilityPipeline(UUID eventId, List<SeatEntity> seats) {
            this.eventId = eventId;
            this.seats = seats;
        }

        @Override
        public Object doInRedis(RedisConnection connection) {
            byte[] bitmapKey = serialize(RedisKeys.eventBitmap(eventId));
            for (SeatEntity seat : seats) {
                connection.stringCommands().getBit(bitmapKey, seat.getSeatIndex());
            }
            for (SeatEntity seat : seats) {
                connection.keyCommands().exists(serialize(RedisKeys.seatLock(eventId, seat.getSeatNumber())));
            }
            return null;
        }

        private static byte[] serialize(String value) {
            return RedisSerializer.string().serialize(value);
        }
    }
}
