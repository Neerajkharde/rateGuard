package com.neeraj.rateguard.interceptor;

import com.neeraj.rateguard.exception.MissingClientIdException;
import com.neeraj.rateguard.exception.RateLimitExceededException;
import com.neeraj.rateguard.limiter.RateLimiter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerExceptionResolver;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class RateLimiterInterceptor implements HandlerInterceptor {

    private final RateLimiter rateLimiter;
    private final HandlerExceptionResolver exceptionResolver;

    public RateLimiterInterceptor(
            RateLimiter rateLimiter,
            @Lazy
            @Qualifier("handlerExceptionResolver")
            HandlerExceptionResolver exceptionResolver
    ) {
        this.rateLimiter = rateLimiter;
        this.exceptionResolver = exceptionResolver;
    }

    public boolean preHandle( HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        // The controller never knows a rate limiter exists anymore.
        String clientId = request.getHeader("X-Client-Id");

        if (clientId == null || clientId.isBlank()) {
            exceptionResolver.resolveException(
                    request,
                    response,
                    null,
                    new MissingClientIdException("Missing X-Client-Id header")
            );
            return false;
        }

        if (!rateLimiter.allowRequest(clientId)) {
            exceptionResolver.resolveException(
                    request,
                    response,
                    null,
                    new RateLimitExceededException("Rate limit exceeded")
            );

            return false;
        }

        // We're telling Spring:
        //
        //"Hey, here's an exception. Handle it exactly as if it had been thrown from a controller."

        return true;
    }

}
