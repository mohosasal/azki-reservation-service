# Azki Reservation Service

## Problem
Nearest available time slot reservation safely under concurrent requests.

## Key Decisions

- MySQL is the reservation source of truth and consistency
- Pessimistic lock + skipping locked rows prevent cocurrent request of claiming same slot
- DB unique constraints preserver the correct state plus proper indexes for read queries
- Reservation and cancellation requests are transactional for consistency
- Mutable slot availability in not cached for correctness
- existing users are caffeine cached
- testcontainers are used for precise DB tests

----->

**more details** on Decisions + reasoning + Nice-to-haves + trade-offs are in [technical documentation](#documentation).

## Architecture
The project is using [Hexagonal Architecture](https://alistair.cockburn.us/hexagonal-architecture/):

```text
com.azki
├── config
├── util
└── reservation
    ├── api
    ├── application
    ├── domain
    └── infrastructure
```

## API

### Reserve nearest slot

```http
POST /api/reservations
```

```json
{
  "userId": 1,
  "referenceTime": "2024-12-29T09:00:00"
}
```

### Cancel reservation

```http
DELETE /api/reservations/{id}
```

Swagger UI:

```text
http://localhost:8080/swagger-ui/index.html
```

## Run

Requirements: Docker and Docker Compose.

```bash
docker compose up --build
```

The API starts at:

```text
http://localhost:8080
```

## Test

Docker must be running because integration tests use MySQL Testcontainers.

```bash
./gradlew test
```

## Load Test

[k6](https://grafana.com/docs/k6/latest/using-k6/) is used to generate concurrent HTTP traffic and verify latency thresholds.
run when app is running.

```bash
BASE_URL=http://localhost:8080 k6 run load-tests/reserve-api.js
```

The included result is a local baseline, not a production capacity guarantee.

## Documentation

- [Reservation Domain And Persistence Design](docs/0001-reservation-domain-persistence-design.md)
- [Reservation Concurrency Strategy](docs/0002-reservation-concurrency-strategy.md)
- [Cache Strategy](docs/0003-cache-strategy.md)
- [Performance And Scalability](docs/0004-performance-and-scalability.md)
- [Task Description](docs/Project%20Description/Task%20Description.pdf)

## Technology

Java 21, Spring Boot, MySQL, Flyway, Testcontainers, Caffeine, OpenAPI, k6 and Docker Compose.

## Out Of Scope

- JWT-based authentication was not required in this task and was not utilized.
- Distributed caching was not introduced since the availability of the reservations is mutable and the data should be stored in MySQL.
- Large production-grade infrastructure like Redis clusters, database replication, etc., was not used.
- Manual asynchronous processing was not used since the reservation commands should be synchronous.
- The guarantees of capacity in production require the actual infrastructure and a million-row test dataset.
