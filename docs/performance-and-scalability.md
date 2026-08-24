# Performance And Scalability

## Context

This Project is about a reservation system with many users requesting reservation concurrently with criterias bellow:
- The API should respond under 100ms under high TPS
- each DB table has over 1M rows
- Consistency should be the first concern
- `POST /api/reservations` is the hot path

In this Document we will explain the steps till now to achive this goal and the step needed further if needed

## DB Strategy

main reservation DB query :

```text
SELECT *
FROM available_slots
WHERE is_reserved = FALSE
AND start_time >= ?
ORDER BY start_time, id
LIMIT 1
FOR UPDATE SKIP LOCKED;
```
index :

```text
available_slots(is_reserved, start_time, id)
```

DB protections:

```text
UNIQUE active_slot_id
CHECK reservation status and cancelled_at consistency
FOREIGN KEY user_id
FOREIGN KEY slot_id
```

FOR UPDATE SKIP LOCKED : allowing concurrent request while preventing active request to stop on a lock and long wait

---> So mysql is the consistency and correctness source

DB Connection Pooling Config

```text
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=5
spring.datasource.hikari.connection-timeout=1000
spring.datasource.hikari.validation-timeout=500
spring.datasource.hikari.idle-timeout=600000
spring.datasource.hikari.max-lifetime=1800000
```
the config above allows controlled parallelism and preventing unbounded pressure on DB
note that the values above are not final production ready because they need to tune based on :

- number of app replicas
- load test result
- networking
- DB machines capabilities
- and ...

## Caching Strategy

As it's told in cache-strategy.md, for now and simplicity cache is not used for reservation flow because of too many concurrent wirtes on slot
to prevent inconsistency between DB and Cache
For now cache is used only on High reads like User Entity for safety and preveing too many db calls for user
For now:

| DB Operation        | Cache Strategy           |
|---------------------|--------------------------|
| select nearest slot | no cache for consistency |
| reservation         | no cache                 |
| cancell             | no cache                 |
| user                | caffine cache            |
| future read apis    | short lived cache        |
| static data         | CDN Caching              |
| region based cache  | DNS + CDN                |

at the end of the cache-strategy.md , future Cache implementations are listed

## Horizontal Scaling

**_gateway level_** : we can use rate limit on user_id, bloom filter, DNS + CDN level load balancing and ...

**_App level_** : the app is designed stateless , so we can have multiple instance of app :
- we should consider available cpu and ram on machine
- we should consider network and db pool saturation

**_redis level_** : using cluster redis for sharding data and spread the load in case of using shared cache in future

**_DB level_** : using db replication with write on primary read
based on the situatin , using best read/write strategy, sharding and ...

## Latency Target
The task mentions always under 100ms response time under high TPS but the metric is not enough
### metrics
- p95 latency
- p99 latency
- error rate
- database CPU
- lock wait time
- slow queries
- connection pool saturation
### capacity estimate
we should do a rough estimation for example :

```text
pool size = 20
p95 transaction time = 25ms
20 * (1000ms / 25ms) = 800 reservation transactions/sec
```

but this is not very accurate because many paramters like database CPU, disk latency, lock waits, network latency, JVM behavior, MySQL configuration, and the number of application instances can affect
so i prevent doing the estimate for this task for simplicity

## Load Test

we can use load test tool **_k6_** to before claiming anything and based on the results , we consider the bottlenecks and modify them before production load
for example we can do the load test on scenario bellow

```text
1. seed many users
2. seed many available slots
3. run concurrent POST /api/reservations requests
4. measure p95 and p99 latency
5. verify error rate
6. verify there are no duplicate active reservations
7. inspect MySQL slow queries and lock waits
```
for now we do it with bare minimul load test

### initial load test result

A first naive k6 load test run on default task data seed results are :

**_config_**
- virtual users: 20
- duration: 30s
- endpoint: POST /api/reservations

**_results_**
- total requests: 5200
- throughput: about 173 requests/second
- average latency: 14.31ms
- median latency: 14.18ms
- p95 latency: 21.38ms
- max latency: 30.32ms
- failed HTTP requests: 0%
- business checks passed: 100%

this results show that for a basic local test, the API stayed under 100ms p95 with 100% business correctness which is a good signal.
but we should not interfere it for production... more strong version to mock the production behaviour :
- seed more data
- mock the DB and APP Replication and horizontal scaling
- implementing the Redis shared cache
then based on that result we can do a better estimataion for the production

## future improvements

- DB partitioning based on slot start time ranges
- heavy seeded data load test
- performance monitorings and metrics
- really carefully designed redis shared cache
- ...



