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

    @GetMapping("/test")
    public String test(@RequestParam String clientId) {

        if (rateLimiter.allowRequest(clientId)) {
            return "✅ Request Allowed";
        }

        return "❌ Rate Limit Exceeded";
    }
}
