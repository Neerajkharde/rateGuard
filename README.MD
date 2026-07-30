# 🚦 RateGuard

A production-inspired **distributed rate limiter** built with **Spring Boot**, **Redis**, and the **Sliding Window Algorithm**.

RateGuard protects APIs from excessive traffic by limiting the number of requests a client can make within a configurable time window. It supports endpoint-specific configurations, atomic Redis operations using Lua scripting, monitoring with Micrometer and Spring Boot Actuator, and is fully Dockerized for easy deployment.

> 📖 **Want to understand the implementation, architecture, design decisions, and internal working?**
> Please refer to **[Technical_Details.md](Technical_Details.md)** for a complete technical deep dive.

---

## ✨ Features

- Sliding Window Rate Limiting
- Redis Sorted Sets for request tracking
- Atomic Lua Script execution
- Endpoint-specific rate limits
- Configurable default rate limits
- Spring Boot Interceptor based implementation
- Global Exception Handling
- Micrometer Metrics
- Spring Boot Actuator
- Dockerized deployment

---

## 🛠️ Tech Stack

- Java 25
- Spring Boot 4
- Redis
- Lua
- Micrometer
- Spring Boot Actuator
- Docker
- Maven

---

## 🚀 Getting Started

### Prerequisites

- Java 25
- Docker & Docker Compose (recommended)

### Clone the repository

```bash
git clone https://github.com/Neerajkharde/rateGuard.git
cd RateGuard
```

### Run using Docker

```bash
docker compose build
docker compose up
```

The application will start on:

```
http://localhost:8080
```

---

## ⚙️ Configuration

Rate limits are configurable in `application.yml`.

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

    "[/payments]":
      max-requests: 2
      window-size: 60
```

---

## 📊 Monitoring

Spring Boot Actuator endpoints:

```
/actuator/health
/actuator/metrics
```

---

## 📁 Project Structure

```
src
├── config
├── controller
├── exception
├── interceptor
├── metrics
├── properties
├── ratelimiter
└── resources
```

---

## 🧪 Sample Endpoints

```
GET /login
GET /payments
GET /products
```

---

## 🔮 Future Enhancements

- Prometheus integration
- Grafana dashboards
- Redis Cluster support
- Multiple application instances
- User/API-key based rate limiting
- Additional rate limiting strategies

---

## 📚 Documentation

- **README.md** → Project overview and setup
- **Technical_Details.md** → Architecture, implementation details, algorithms, design decisions, and internal workflow

---

## 👨‍💻 Author

**Neeraj Kharde**