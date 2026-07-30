package com.neeraj.rateguard.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "rate-limiter")
public record RateLimiterProperties(
        int maxRequests,
        long windowSize) {
}
