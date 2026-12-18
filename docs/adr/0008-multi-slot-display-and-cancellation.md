# ADR 0008: Multi-slot display and cancellation

- Status: Accepted
- Date: 2026-12-18

## Context

A Multi-slot booking creates several `Booking` records, one per `Slot`. The day view already uses a `Slot` board with `Free` and `Booked` cells, and cancellation is already defined per `Booking`.

## Decision

The day view keeps showing `Free` and `Booked` per Room and `Slot`. Each `Booking` created by a Multi-slot booking has its own schedule entry and its own cancel action.

No block or group entity is introduced for display or cancellation. ADR 0004 remains in force.

## Options considered and rejected

- One “Cancel booking block” action was rejected because it would require a new block/group identity and rules.
- Showing the block as one schedule item while storing per-`Slot` Bookings was rejected because it adds view grouping logic without changing the domain rules.

## Consequences

- A Multi-slot booking of 3 hours appears as 3 Booked `Slot` cells.
- Each created `Booking` can be cancelled only by its Booking author and only before its `Slot` starts, as specified in `GLOSSARY.md`.
- Cancelling one `Slot` does not cancel the other Bookings created by the same action.
- No new domain concept or persistence structure is needed for grouping.
