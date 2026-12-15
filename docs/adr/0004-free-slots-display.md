# ADR 0004: Free slots display

- Status: Accepted
- Date: 2026-12-15

## Context

The prototype compared two ways to show the free slots for one Room and one day:
a timeline list and a slot board grid.

## Decision

Roomly will use the `Slot` board concept for the final day view: a clear Room-by-Slot
grid will show `Free` and `Booked` states. The implementation is not limited to the
throwaway prototype; it is an accepted design direction for the server-rendered page.

The throwaway prototype branch remains separate from `main` and must not be merged
as implementation.

## Consequences

- Availability can be scanned quickly across Rooms and Slots.
- Booked cells can include Booking time, Room, User name, Purpose, and a cancel action.
- Free cells can contain a booking action.
- The final implementation must use seeded and database-backed data rather than
  prototype records.
