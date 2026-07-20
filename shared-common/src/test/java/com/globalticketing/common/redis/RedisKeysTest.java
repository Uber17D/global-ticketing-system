package com.globalticketing.common.redis;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import java.util.UUID;

import org.junit.jupiter.api.Test;

class RedisKeysTest {

    @Test
    void formatsRedisKeysFromContract() {
        UUID eventId = UUID.fromString("11111111-1111-1111-1111-111111111111");

        assertThat(RedisKeys.eventBitmap(eventId))
                .isEqualTo("event:11111111-1111-1111-1111-111111111111:bitmap");
        assertThat(RedisKeys.seatLock(eventId, "A-12"))
                .isEqualTo("event:11111111-1111-1111-1111-111111111111:seat:A-12");
        assertThat(RedisKeys.waitlist(eventId))
                .isEqualTo("waitlist:11111111-1111-1111-1111-111111111111");
    }

    @Test
    void rejectsInvalidSeatId() {
        UUID eventId = UUID.randomUUID();

        assertThatThrownBy(() -> RedisKeys.seatLock(eventId, "A:12"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("seatId");
    }

    @Test
    void usesFiveMinuteSeatLockTtl() {
        assertThat(RedisPolicy.SEAT_LOCK_TTL).isEqualTo(Duration.ofMinutes(5));
    }
}
