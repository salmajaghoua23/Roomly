# ADR 0006: Contiguous multi-slot selection

- Status: Accepted
- Date: 2026-12-18

## Context

The change request targets whole morning or afternoon bookings. A Multi-slot booking must stay simple and must avoid the case where someone else takes an hour in the middle.

## Decision

A Multi-slot booking selects consecutive `Slot`s for the same Room and date, specified by:

- a start `Slot`; and
- a duration of 1 to 4 hours.

The server expands the selection into 1 to 4 consecutive `Slot`s. The action is refused if the block crosses 20:00, since the last `Slot` is 19:00-20:00.

Non-contiguous `Slot` selections are not supported in one Multi-slot booking action.

This supersedes the part of ADR 0002 that required longer bookings to be made one `Slot` at a time.

## Options considered and rejected

- Contiguous range by start `Slot` and end `Slot` was rejected because start plus duration is simpler and avoids inclusive/exclusive end ambiguity.
- Any set of `Slot`s, including non-contiguous selections, was rejected because it would make the UI and validation more complex and is less aligned with a morning or afternoon block.

## Consequences

- A User can book a morning or afternoon block in one action.
- Validation stays simple: count the selected `Slot`s and check the fixed daily grid boundary.
- The maximum of 4 hours keeps the change bounded and avoids allowing most of a day to be reserved in one action.
- Users needing more than 4 hours must make another booking action, subject to all existing rules.
