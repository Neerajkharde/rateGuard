package com.neeraj.rateguard.interceptor;

import com.neeraj.rateguard.exception.MissingClientIdException;
import com.neeraj.rateguard.exception.RateLimitExceededException;
import com.neeraj.rateguard.limiter.RateLimiter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@RequiredArgsConstructor
public class RateLimiterInterceptor implements HandlerInterceptor {

    private final RateLimiter rateLimiter;

    public boolean preHandle( HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        // The controller never knows a rate limiter exists anymore.
        String clientId = request.getHeader("X-Client-Id");

        if (clientId == null || clientId.isBlank()) {
            throw new MissingClientIdException("Missing X-Client-Id header");
        }

        if (!rateLimiter.allowRequest(clientId)) {
            throw new RateLimitExceededException("Rate limit exceeded");
        }

        return true;
    }

}
