# ADR 0001: Reservation Domain And Persistence Design

## Context

This Project is about reservation system. In this document we aim to design Domain and its behaviour and constraints
The system should select the nearest slot for user safely and works correct under certain circumestancs
many users may try to reserver same slot ... so the system Domain and its rules should make it safe

the persistence layer is derived from those rules and is a infrastructre that forces the state to behave under domain desgin

## Domain Model

### User
user is the basic user identity
**attrs :**
  - `id`
  - `username`
  - `email`
  - `password`
  - `created_at`

### Available Slot

this represents a timeslot to be reservered
**attrs:**
  - `id`
  - `start_time`
  - `end_time`
  - `is_reserved`

slot is available when : is_reserverd = false
and considered reserverd when : is_reserved = true

### Reservation

this is a connection between a user and slot
**attrs** :
  - `id`
  - `user_id`
  - `slot_id`
  - `created_at`

## Domain Rules

  - an slot should only have at most one reservation at a time
  - reserving a slot should create a reservation in atomic one atomic operation
  - cancellation should set the reservation CANCELLED and its cancelled_at and free the slot again in one atomic operation
  - ACTIVE reservation blocks a slot
  - for nearest slot selection , slots ordering is defined based on (start_time, id)
  - as the project main problem does not imply , a user can have multiple reservations

## Flow

### Reserve

  - user sent a request for reservation with a reference time
  - we find the nearest slot reservatin which its start_time <= request reference time
  - slot is reserved and reservation is created

### Cancell

- find the reservation
- mark it from ACTIVE to CANCELLED
- set cancelled_At
- find and protect slot and make it available

the important point is doint operations in one transaction with accurate attomicity and isolation configs
## Persistence Descisions

### 1.Engine

  - The project Definition Clearly says using H2 or mysql.
We will use H2 for test environment Only because H2 does not shows
production behaviors like concurrency , row locking and ...
We will use mysql 8.4 engine for real development db as it acts nearly like production db
Giving Options H2 does not provider as the project clearly needs them

  - for timestamp, we are going to use UTC as deploying project in different
  servers in different areas may cause inconsisteny base on timeZones

  - An slot can be reserved only when :
    - is_reserved = false
    - start time >= request time
    - earliest matching row

  - though reservation entity is enough for claiming and finding slot reseravtion but keeping is_reserverd in slot enitity makes the look up for hot queries fast and we do not need join


## Tables

### users
basic user entity needed for identity

  - id
  - username
  - email
  - password
  - created_at

rules :
  - username is unique
  - email is unique

### available_slots
for time slots

  - id
  - start_time
  - end_time
  - is_reserved

rules:
  - start_time and end_time are required and start_time < end_time
  - is_reservered is required with default value false
  - duplicate slots are not allowed

### resevations

relationship between user and slot

statuses:
  - `ACTIVE`
  - `CANCELLED`

  - id
  - user_id
  - slot_id
  - status
  - active_slot_id
  - created_at
  - cancelled_at

rules
  - user_id refrences user.id
  - slot_id references available_slots.id
  - only one `ACTIVE` reservation can exist for a slot
  - multiple `CANCELLED` reservations may exist for the same slot because they are historical records
## Indexing

the main hot path is finding nearest timeslot based on the flow and user load
- **proposed index**: available_slots(is_reserved, start_time, id)

also based on the domain constraints told above these are required also
  - UNIQUE reservations(active_slot_id)
  - INDEX reservations(user_id)
  - INDEX reservations(slot_id)

Because MySQL does not support partial unique indexes, `active_slot_id` is a generated column.

It is equal to `slot_id` when reservation status is `ACTIVE`, otherwise it is `NULL`.

A unique index on `active_slot_id` prevents two active reservations for the same slot while allowing multiple cancelled reservations, because MySQL allows multiple `NULL` values in a unique index.

### Trade-Offs

having a is_reserved for slot entity is denormalization and system must keep the state consistent with the reservation state in order to no getting into incosisent state
for example is_reserved is true but there are no reservations
but this make the queries faster without need to join operations

for reserve cacellation soft delete is considered as to maintain the history and also hard delete s bad practice
but as mysql does not have soft delete built-in , it adds more complexity

