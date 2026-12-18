# ADR 0007: Multi-slot validation and atomicity

- Status: Accepted
- Date: 2026-12-18

## Context

ADR 0003 keeps the database as the final guarantee against Double booking, including concurrent requests. A Multi-slot booking must not create only part of the requested block when a `Slot` is invalid, started, outside the Booking horizon, already Booked, or would otherwise break an existing rule.

## Decision

The server validates the entire Multi-slot booking selection before saving any `Booking`. It checks every selected `Slot` for:

- validity in the fixed `Slot` grid;
- the Booking horizon;
- a `Slot` that has already started;
- Room and User Double booking conflicts;
- Staff-only room access; and
- Purpose length.

All Bookings for the action are created in one transaction. If any pre-check fails or any database uniqueness constraint is violated, the whole action is rolled back and the UI returns one clear refusal message. No Booking from that action remains.

## Options considered and rejected

- Checking each `Slot` as it is saved without a whole-block transaction was rejected because it can leave a partial block when a later `Slot` fails.
- Locking the Room or User for the whole block was rejected because it adds contention and complexity not needed alongside the existing unique constraints.

## Consequences

- The all-or-nothing behavior of ADR 0005 is enforced, including concurrent database conflicts.
- ADR 0003 remains in force: the existing unique constraints remain the final guarantee against Double booking.
- The service must map both pre-check failures and constraint violations to clear user-facing messages.
- Users do not receive a partially created block.
