# ADR 0003: Unique constraints and in-memory H2

- Status: Accepted
- Date: 2026-12-14

## Context

The brief states rooms are double-booked all the time. The plan also forbids the same User from booking two Rooms in the same Slot. The application is a small campus prototype with demo data and a 4-6 story scope.

## Decision

Roomly uses an in-memory H2 database. Rooms, demo Users, and Bookings are created at startup; Booking data is lost when the application stops.

To prevent double booking, the database enforces uniqueness:
- `(room_id, date, start_time)` unique: one Booking per Room per Slot.
- `(user_id, date, start_time)` unique: one Booking per User per Slot.

The booking service performs pre-checks to return clear messages. If a concurrent request slips past a pre-check, the database constraint violation is caught and translated into the same clear user-facing conflict message.

## Options considered and rejected

### Persistence (Q19)
- **B: File-based H2 database** — Rejected. It keeps Bookings across restarts, but it leaves persistent test data, requires manual cleanup, and raises migration questions when the schema changes.
- **C: External database (PostgreSQL, etc.)** — Rejected. It is closer to production, but infrastructure and configuration are out of scope for 4-6 user stories.

### Double-booking protection (Q20)
- **B: Server-side checks only** — Rejected. It is simpler for a sequential demo, but two simultaneous requests can both pass the check and create a double booking.
- **C: Pessimistic lock or serializable transaction** — Rejected. It can also protect more complex rules, but it adds unnecessary complexity and contention risk for fixed Slots.

## Consequences

- The database is the final guarantee against double bookings, including concurrent requests.
- Tests are reproducible because each run starts from known demo data.
- Bookings are not durable across restarts, which is acceptable for the prototype.
- Moving to persistent storage later will require datasource configuration and migration decisions.
