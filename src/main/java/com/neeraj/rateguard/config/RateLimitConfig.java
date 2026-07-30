package com.neeraj.rateguard.config;

public record RateLimitConfig(
        int maxRequests,
        int windowSize
) {}