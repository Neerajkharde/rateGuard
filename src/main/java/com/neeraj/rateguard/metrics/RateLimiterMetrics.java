package com.neeraj.rateguard.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;
import io.micrometer.core.instrument.Timer;

@Component
public class RateLimiterMetrics {

    private final Counter allowedRequests;
    private final Timer redisExecutionTimer;
    private final Counter blockedRequests;

    public RateLimiterMetrics(MeterRegistry meterRegistry) {

        this.allowedRequests = Counter.builder("rateguard.requests.allowed")
                .description("Total allowed requests")
                .register(meterRegistry);

        this.blockedRequests = Counter.builder("rateguard.requests.blocked")
                .description("Total blocked requests")
                .register(meterRegistry);

        this.redisExecutionTimer = Timer.builder("rateguard.redis.execution")
                .description("Redis Lua script execution time")
                .register(meterRegistry);
    }

    public void incrementAllowed() {
        allowedRequests.increment();
    }

    public void incrementBlocked() {
        blockedRequests.increment();
    }

    public Timer redisExecutionTimer() {
        return redisExecutionTimer;
    }
}