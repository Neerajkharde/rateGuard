package com.neeraj.rateguard.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Map;

@ConfigurationProperties(prefix = "rate-limiter")
public record RateLimiterProperties(
        RateLimitConfig defaultConfig,
        Map<String, RateLimitConfig> endpoints
) {}
