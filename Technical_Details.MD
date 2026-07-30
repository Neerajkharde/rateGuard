# 🧠 Technical_Details.md

> A technical deep dive into the architecture, design decisions, and implementation of **RateGuard**.

---

# Table of Contents

1. Project Overview
2. Problem Statement
3. High-Level Architecture
4. Request Lifecycle
5. Sliding Window Algorithm
6. Redis Data Model
7. Lua Script & Atomicity
8. Configuration Management
9. Monitoring & Metrics
10. Docker Deployment
11. Design Decisions
12. Future Improvements

---

# 1. Project Overview

RateGuard is a distributed rate limiting service built using **Spring Boot** and **Redis**.

The primary objective of the project is to prevent API abuse by limiting the number of requests a client can make within a configurable time window.

Instead of implementing a simple Fixed Window algorithm, RateGuard uses a **Sliding Window Algorithm**, which provides smoother and more accurate request limiting.

The project demonstrates several backend engineering concepts including:

- Sliding Window Rate Limiting
- Redis Sorted Sets
- Lua Scripting
- Spring Boot Interceptors
- Configuration Properties
- Micrometer Metrics
- Dockerized Deployment

---

# 2. Problem Statement

Suppose a login API receives thousands of requests every second.

Without rate limiting:

- Brute-force attacks become easier.
- APIs can be spammed.
- Backend resources are wasted.
- One client can negatively impact others.

The goal is to enforce limits such as:

| Endpoint | Limit |
|----------|------:|
| /login | 3 requests / minute |
| /payments | 2 requests / minute |
| /products | 100 requests / minute |
| Others | 5 requests / minute |

Whenever the configured limit is exceeded, the server responds with **HTTP 429 (Too Many Requests).**

---

# 3. High-Level Architecture

```
                Client
                   │
                   ▼
        DispatcherServlet
                   │
                   ▼
      RateLimiterInterceptor
                   │
                   ▼
     SlidingWindowRateLimiter
                   │
         Redis Lua Script
                   │
                   ▼
               Redis
```

### Components

### DispatcherServlet

Receives every incoming HTTP request.

### RateLimiterInterceptor

Intercepts requests before reaching the controller.

It decides whether the request should be allowed or rejected.

### SlidingWindowRateLimiter

Implements the Sliding Window algorithm.

### Redis

Stores request timestamps.

### Lua Script

Executes all Redis operations atomically.

---

# 4. Request Lifecycle

Whenever a request arrives:

```
Client

↓

DispatcherServlet

↓

RateLimiterInterceptor

↓

Find endpoint configuration

↓

Execute Lua Script

↓

Allowed?

YES -----------------> Controller

NO ------------------> HTTP 429
```

The controller is executed **only if** the interceptor returns `true`.

Otherwise, a `RateLimitExceededException` is thrown and handled globally.

---

# 5. Sliding Window Algorithm

For every request:

1. Remove expired timestamps.
2. Count requests inside the active window.
3. Compare with configured limit.
4. If limit exceeded:
   - Reject request.
5. Otherwise:
   - Insert current timestamp.
   - Allow request.

This provides a continuously moving window instead of fixed intervals, preventing burst traffic at window boundaries.

---

# 6. Redis Data Model

Each client and endpoint combination gets its own Redis key.

Example:

```
rate:192.168.1.12:/login
```

The value is stored as a **Sorted Set**.

Example:

```
Score

1722451001000

1722451003000

1722451010000
```

Each score represents the request timestamp.

Sorted Sets were chosen because they support:

- Ordered timestamps
- Efficient deletion
- Fast counting
- Range queries

Operations used:

```
ZREMRANGEBYSCORE

ZCARD

ZADD

EXPIRE
```

---

# 7. Lua Script & Atomicity

A rate limit check consists of multiple Redis operations.

Without Lua:

```
Delete expired entries

↓

Count requests

↓

Insert new timestamp
```

If multiple requests arrive simultaneously, race conditions can occur.

Lua executes all Redis commands as a **single atomic operation**, ensuring consistency without requiring distributed locks.

---

# 8. Configuration Management

Rate limits are externalized using Spring Boot configuration properties.

Example:

```yaml
rate-limiter:

  default-config:
    max-requests: 5
    window-size: 60

  endpoints:

    "[/login]":
      max-requests: 3
      window-size: 60
```

Advantages:

- No code changes required.
- Easy to add new endpoints.
- Centralized configuration.

---

# 9. Monitoring & Metrics

Micrometer is used to expose application metrics.

Available Actuator endpoints:

```
/actuator/health

/actuator/metrics

/actuator/prometheus
```

Custom metrics include:

- Allowed requests
- Blocked requests
- Redis execution time

Logging captures:

- Allowed requests
- Blocked requests
- Redis failures

---

# 10. Docker Deployment

The project uses a multi-stage Docker build.

```
Builder Image

↓

Compile Spring Boot

↓

Create Executable JAR

↓

Runtime Image

↓

Run Application
```

Docker Compose starts:

- Spring Boot application
- Redis server

within the same Docker network.

The application connects to Redis using the service name instead of `localhost`.

---

# 11. Design Decisions

### Why Sliding Window?

Provides more accurate rate limiting than Fixed Window by avoiding burst traffic at window boundaries.

---

### Why Redis?

- Extremely fast
- In-memory storage
- Supports Sorted Sets
- Ideal for distributed systems

---

### Why Sorted Sets?

- Ordered timestamps
- Efficient cleanup
- Fast range operations

---

### Why Lua?

Guarantees atomic execution of all Redis commands involved in rate limiting.

---

### Why Interceptor?

Interceptors execute before controller methods and integrate naturally with Spring MVC, making them ideal for request validation.

---

# 12. Future Improvements

Possible enhancements include:

- Prometheus integration
- Grafana dashboards
- Redis Cluster support
- Multiple application instances
- API key based rate limiting
- Additional rate limiting algorithms
- Dynamic configuration updates

---

# Conclusion

RateGuard demonstrates how a production-inspired rate limiter can be built using Spring Boot and Redis while following clean architectural principles.

The project focuses on correctness, configurability, observability, and scalability, making it a solid foundation for understanding distributed rate limiting systems.
