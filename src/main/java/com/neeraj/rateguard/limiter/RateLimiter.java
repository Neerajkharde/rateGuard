package com.neeraj.rateguard.limiter;

public interface RateLimiter {
    boolean allowRequest(String key, String requestPath);
    // This lets us swap algorithms without changing the rest of the application.
}

//RateLimiter
//      ▲
//              │
//              ┌────┴────────────────────┐
//              │                         │
//SlidingWindowLimiter   TokenBucketLimiter
//FixedWindowLimiter
//        LeakyBucketLimiter

//Tomorrow,
// if someone asks for a Token Bucket algorithm, you just add another implementation.