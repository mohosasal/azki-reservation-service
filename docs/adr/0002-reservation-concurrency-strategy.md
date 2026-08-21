# Reservation Concurrency Strategy

## Context

- **p1**: The main risk it this project Domain is Cuncurrency issues ... is_reserved by itself is not enough as two users can see one slot free and both try to reserve it
- **p2**: also the consisntecy between reservation and time slot is important... for example slot is free but reservation on it is ACTIVE !
- **p3**: the slot should be only resereved by one reseravation at a time


## Decision

- reservatin usecase (clean Architecure) should be run in one transaction
- select nearest slot and create ACTIVE reservation is in one transactional operation
- mysql should lock the row while claiming a reservation
- transaction isolation level is REPEATABLE READ as The **For Update** itself locks the rwo explicitly
- for uniqunes of the reservation per slot, active_slot_id = slot_id when status = 'ACTIVE', otherwise NULL is added as column in reservation table

## Trade-Offs
??


