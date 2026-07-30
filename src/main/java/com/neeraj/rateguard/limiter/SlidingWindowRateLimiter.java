package com.neeraj.rateguard.limiter;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class SlidingWindowRateLimiter implements RateLimiter{

    private final StringRedisTemplate redisTemplate;
    private static final int MAX_REQUESTS = 5;
    private static final long WINDOW_SIZE = 60; // seconds

    @Override
    public boolean allowRequest(String clientId) {

        // Logic will come here
        long currentTime = System.currentTimeMillis() / 1000;

        // Redis key for the client
        String key = "rate:" + clientId;
        // Each user gets their own Sorted Set.

        redisTemplate.opsForZSet()
                .removeRangeByScore(
                        key,
                        0,
                        currentTime - WINDOW_SIZE
                );
//        No loops.
//        No scanning in Java.
//        Redis does it internally in O(log N).

        Long requestCount = redisTemplate.opsForZSet().zCard(key);
        // zCard will return the number of elements in the sorted set,
        // which is the number of requests in the last 60 seconds.

        if (requestCount != null && requestCount >= MAX_REQUESTS) {
            return false;
        }

        // Add the current request to the sorted set with the current timestamp as the score
        redisTemplate.opsForZSet()
                .add(
                        key,
                        String.valueOf(currentTime) + ":" + UUID.randomUUID(), // unique value for each request
                        currentTime
                );

        redisTemplate.expire(
                key,
                Duration.ofSeconds(WINDOW_SIZE)
        );

        return true;
    }

}
