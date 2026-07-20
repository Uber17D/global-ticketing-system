package com.globalticketing.common.redis;

import java.time.Duration;

public final class RedisPolicy {

    public static final Duration SEAT_LOCK_TTL = Duration.ofMinutes(5);

    private RedisPolicy() {
    }
}
