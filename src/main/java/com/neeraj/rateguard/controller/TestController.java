package com.neeraj.rateguard.controller;

import com.neeraj.rateguard.limiter.RateLimiter;
import com.neeraj.rateguard.service.RedisService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class TestController {
    private final RateLimiter rateLimiter;

    @GetMapping("/login")
    public String login() {
        return "Hello from RateGuard. You are Logged IN";
    }

    @GetMapping("/payments")
    public String payments() {
        return "Processing Payments";
    }

    @GetMapping("/products")
    public String products() {
        return "Ordering Products";
    }
}
