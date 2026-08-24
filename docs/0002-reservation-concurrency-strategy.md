# Reservation Concurrency Strategy

## Context

- **p1**: The main risk it this project Domain is Concurrency issues ... is_reserved by itself is not enough as two users can see one slot free and both try to reserve it
- **p2**: also the consistency between reservation and time slot is important... for example slot is free but reservation on it is ACTIVE !
- **p3**: the slot should be only reserved by one reservation at a time


## Decision

- reservation use case (clean Architecture) should be run in one transaction
- select nearest slot and create ACTIVE reservation is in one transactional operation
- mysql should lock the row while claiming a reservation
- transaction isolation level is REPEATABLE READ as The **For Update** itself locks the rwo explicitly
- for unique of the reservation per slot, active_slot_id = slot_id when status = 'ACTIVE', otherwise NULL is added as column in reservation table

## Trade-offs

- Using the `SKIP LOCKED` clause increases throughput since the request can pick up another slot rather than waiting, but it is not necessarily fair.
- When all available slots are temporarily locked, the request may report that there is no availability even though another transaction might roll back at a later time.
- Pessimistic locking results in locking overhead and potential deadlock, therefore, short transactions with consistent locking order are required.
- Using the locking statement query relies on MySQL and limits database portability.
- The unique active-slot constraint consumes extra storage and write operations but ensures correctness of the system.


