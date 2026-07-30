package com.neeraj.rateguard.limiter;

import com.neeraj.rateguard.config.RateLimiterProperties;
import com.neeraj.rateguard.metrics.RateLimiterMetrics;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;
import io.micrometer.core.instrument.Timer;

import java.time.Duration;
import java.util.Collections;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class SlidingWindowRateLimiter implements RateLimiter{

    private final StringRedisTemplate redisTemplate;
    private final RateLimiterMetrics metrics;
    private final RateLimiterProperties properties;
    private final RedisScript<Long> rateLimiterScript;
    private static final Logger logger = LoggerFactory.getLogger(SlidingWindowRateLimiter.class);

    @Override
    public boolean allowRequest(String clientId) {

        // Logic will come here
        long currentTime = System.currentTimeMillis() / 1000;

        // Redis key for the client
        String key = "rate:" + clientId;
        // Each user gets their own Sorted Set.

        String member = currentTime + ":" + UUID.randomUUID();

        Timer.Sample sample = Timer.start();
        try {

            Long result = redisTemplate.execute(
                    rateLimiterScript,
                    Collections.singletonList(key),
                    String.valueOf(currentTime),
                    String.valueOf(properties.windowSize()),
                    String.valueOf(properties.maxRequests()),
                    member
            );

            if (Long.valueOf(1).equals(result)) {
                metrics.incrementAllowed();
                logger.info("RateLimiter ALLOW client={} key={}", clientId, key);
                return true;
            }

            metrics.incrementBlocked();
            logger.warn("RateLimiter BLOCK client={} key={}", clientId, key);
            return false;

        } catch (Exception ex) {

            logger.error(
                    "Redis failure while processing client={} key={}",
                    clientId,
                    key,
                    ex
            );

            throw ex;
        }finally {
            sample.stop(metrics.redisExecutionTimer());
        }
    }

}
