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

## Consequences

- The database is the final guarantee against double bookings, including concurrent requests.
- Tests are reproducible because each run starts from known demo data.
- Bookings are not durable across restarts, which is acceptable for the prototype.
- Moving to persistent storage later will require datasource configuration and migration decisions.
