package ru.dz.autoservice.service;

import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RateLimiter {

    private static final String PREFIX = "rate:";

    private final StringRedisTemplate redis;

    public boolean tryAcquire(String key, int limit, Duration window) {
        String fullKey = PREFIX + key;
        Boolean created = redis.opsForValue().setIfAbsent(fullKey, "1", window);
        long attempts = Boolean.TRUE.equals(created) ? 1 : redis.opsForValue().increment(fullKey);
        return attempts <= limit;
    }
}
