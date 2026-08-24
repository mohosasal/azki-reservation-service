# Cache Strategy

## Context

Azki document file asks to use good caching strategy while keeping the correctness of slot reserving under high write sensitive context and concurrency.
As the documents remined the high TPS , caching can make api responses better but we can't just use it blindly as the apis are mostly write sensitive.
So for now i just consider cache in hot read points of the project and i will consider more caching strategy later if needed

## Main Decision

- we will keep mysql db as source of truth for now for consistency
- slot reservings or ... are being done at db level
- cache is consider for hot read path routes only for now

## Implementation

first candidate that we can choose for read cache is user because :
- user data barely changes ... so caching it is safe mostly
- every reserver Api will lookup user... so caching this entity can save a lot of time
- caffine cache is suitable for that


```text
cache name: users
key: userId
ttl: 10 minutes
max size: 10,000 entries
```

## Nice To Have Cache Strategies

for now the most small and safest cache stragey is chosen and if it was not enough for the project expectation, ideas bellow could be used:

- Caffeine is local to app instance, for scaled situation Redis can be a good candidate
- if read Api is added, for example /api/available-slots?from=2024-12-29T09:00:00 :
  - we can cache the response with short ttl
  - it can reduce a lot of read pressure
  - but it's not trusted and should not be used in post API as source of truth
- we can use redis sorted list for nearest slot available and use Lua script to overally reduce lock pressure of db but because of the complication it brings to make sure about consistency the system needs :
  - idempotency implementation
  - outbox pattern
  - reconcillation between mysql and redis
  - cache/db monitoring to watch the drifft or double write or ...
  - ...
- caching metadata like attributes of slot entity or reservation entity ( not fields like is_reserved !)
- other read heavy write lite apis like listing reservations or user or ...
- rate limit or jwt cache
