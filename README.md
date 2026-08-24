# Azki Reservation Service

## Problem
Nearest available slot reservation under concurrent users.

## Architecture
Domain, Application ports/use cases, Infrastructure persistence, API.

## API
POST /api/reservations
DELETE /api/reservations/{id}

## OpenApi

```text
http://localhost:8080/swagger-ui/index.html
```

## Concurrency Strategy
Transaction + SELECT FOR UPDATE SKIP LOCKED + unique active slot constraint.

## Database
MySQL 8.4, Flyway migrations, indexes.

## Performance Notes
Index on available_slots(is_reserved, start_time, id).
No cache in reserve decision path because availability is mutable.

## Run
docker compose up -d mysql
./gradlew bootRun --args='--spring.profiles.active=local'

## Test
./gradlew test
