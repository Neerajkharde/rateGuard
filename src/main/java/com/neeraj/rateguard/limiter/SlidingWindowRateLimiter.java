package com.neeraj.rateguard.limiter;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Collections;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class SlidingWindowRateLimiter implements RateLimiter{

    private final StringRedisTemplate redisTemplate;
    private final RedisScript<Long> rateLimiterScript;
    private static final int MAX_REQUESTS = 5;
    private static final long WINDOW_SIZE = 60; // seconds

    @Override
    public boolean allowRequest(String clientId) {

        // Logic will come here
        long currentTime = System.currentTimeMillis() / 1000;

        // Redis key for the client
        String key = "rate:" + clientId;
        // Each user gets their own Sorted Set.

        String member = currentTime + ":" + UUID.randomUUID();

        Long result = redisTemplate.execute(
                rateLimiterScript,
                Collections.singletonList(key),
                String.valueOf(currentTime),
                String.valueOf(WINDOW_SIZE),
                String.valueOf(MAX_REQUESTS),
                member
        );

        return result != null && result == 1;
    }

}
