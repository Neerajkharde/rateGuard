                                          ┌───────────────────────────────┐
                                          │            CLIENT             │
                                          │ Browser / Postman / REST API  │
                                          └───────────────┬───────────────┘
                                                          │
                                                  HTTP Request
                                                          │
                                                          ▼
                                  ┌──────────────────────────────────────┐
                                  │        Spring Boot Application       │
                                  └──────────────────────────────────────┘
                                                          │
                                                          ▼
                                       ┌────────────────────────────┐
                                       │     DispatcherServlet      │
                                       └─────────────┬──────────────┘
                                                     │
                                                     ▼
                                   ┌──────────────────────────────────┐
                                   │    RateLimiterInterceptor        │
                                   │  (preHandle() executes first)    │
                                   └─────────────┬────────────────────┘
                                                 │
                                                 ▼
                           ┌──────────────────────────────────────────────┐
                           │       Endpoint Configuration Resolver        │
                           │                                              │
                           │ application.yml                              │
                           │                                              │
                           │ /login     → 3 req / 60 sec                  │
                           │ /payments → 2 req / 60 sec                   │
                           │ default    → 5 req / 60 sec                  │
                           └───────────────┬──────────────────────────────┘
                                           │
                                           ▼
                      ┌────────────────────────────────────────────────────┐
                      │        SlidingWindowRateLimiter Service            │
                      │                                                    │
                      │ Generates Redis Key                               │
                      │ Example:                                          │
                      │ rate:<client-ip>:<endpoint>                       │
                      └──────────────────┬─────────────────────────────────┘
                                         │
                                         ▼
                     ┌─────────────────────────────────────────────────────┐
                     │         Redis Lua Script (Atomic Execution)         │
                     │                                                     │
                     │ 1. Remove expired timestamps                        │
                     │ 2. Count active requests                            │
                     │ 3. Compare against configured limit                 │
                     │ 4. If allowed → Insert current timestamp            │
                     │ 5. Return ALLOW / BLOCK                             │
                     └──────────────────┬──────────────────────────────────┘
                                        │
                                        ▼
                         ┌─────────────────────────────────────┐
                         │              Redis                  │
                         │                                     │
                         │ Sorted Set                          │
                         │                                     │
                         │ Key:                                │
                         │ rate:192.168.1.10:/login            │
                         │                                     │
                         │ Score = Timestamp                   │
                         │ Member = Timestamp + UUID           │
                         └──────────────────┬──────────────────┘
                                            │
                              ┌─────────────┴─────────────┐
                              │                           │
                              ▼                           ▼
                   Allowed Request                 Rate Limit Exceeded
                              │                           │
                              ▼                           ▼
                ┌──────────────────────┐      ┌────────────────────────┐
                │  Controller Method   │      │ RateLimitExceededException │
                └───────────┬──────────┘      └──────────────┬─────────┘
                            │                                │
                            ▼                                ▼
                 Business Logic                  GlobalExceptionHandler
                            │                                │
                            └──────────────┬─────────────────┘
                                           ▼
                                 HTTP Response
                           (200 OK / 429 Too Many Requests)

────────────────────────────────────────────────────────────────────────────────────────

                         Cross-Cutting Components

        ┌────────────────────────────┐    ┌──────────────────────────────┐
        │        Micrometer          │    │           Logging            │
        │                            │    │                              │
        │ • Allowed Requests         │    │ • Allowed Requests           │
        │ • Blocked Requests         │    │ • Blocked Requests           │
        │ • Redis Execution Time     │    │ • Redis Failures             │
        └──────────────┬─────────────┘    └──────────────────────────────┘
                       │
                       ▼
             Spring Boot Actuator
                       │
                       ▼
      /health   /metrics   /prometheus

────────────────────────────────────────────────────────────────────────────────────────

                           Docker Deployment

        ┌─────────────────────────────────────────────────────┐
        │               Docker Compose Network                │
        │                                                     │
        │   ┌──────────────────┐      ┌──────────────────┐    │
        │   │ RateGuard App    │─────▶│ Redis Container  │    │
        │   └──────────────────┘      └──────────────────┘    │
        │                                                     │
        └─────────────────────────────────────────────────────┘