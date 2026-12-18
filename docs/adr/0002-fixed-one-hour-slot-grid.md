# ADR 0002: Fixed one-hour slot grid

- Status: Superseded by ADR 0005 and ADR 0006
- Date: 2026-12-14

> Note: the fixed 1-hour Slot grid remains in force. ADR 0005 and ADR 0006 supersede only the one-click-per-Slot booking flow and the single-Slot-per-action rule.

## Context

The brief asks for a simple way to see what is free, book it, and avoid double bookings. Free-form start/end times make overlap rules, UI selection, and tests more complex. The day view must be easy to use.

## Decision

Roomly uses fixed 1-hour Slots, identical for every Room and every day:
- 08:00-09:00 through 19:00-20:00 (12 Slots per day).
- Slots are half-open intervals: a Slot ending at 09:00 does not overlap the 09:00-10:00 Slot.

A Booking is for one date and one Slot. Booking a longer period means creating multiple Bookings (one click per Slot). The day page defaults to today and the next upcoming Slot; after 20:00 it defaults to tomorrow 08:00. The booking horizon is today through 30 days inclusive. Public holidays and exceptional closures are out of scope.

The `Slot` concept is modeled as an immutable value object; a Booking stores the date and Slot start time, and the end time is derived.

## Options considered and rejected

### Slot grid (Q4)
- **B: Monday-Friday, 08:00-18:00 (10 Slots)** — Rejected. It matches classic class hours and reduces the number of Slots, but it prevents evening and weekend Booking even though the brief does not require that restriction.
- **C: Configurable grid per Room** — Rejected. It is more realistic, but it adds configuration and test complexity for a first scope of 4-6 user stories.

### Slot model (Q16)
- **B: Store `startTime` and `endTime` on `Booking`; keep `Slot` only in the UI** — Rejected. It is a classic schema with existing overlap-query patterns, but it requires validating the 1-hour duration and half-open rule in several places and is easier to bypass.
- **C: `Slot` as a JPA entity/table** — Rejected. It makes Slots explicit and queryable, but it adds joins and reference data for little gain because the grid is fixed.

### Booking horizon (Q6)
- **B: 7 days inclusive** — Rejected. The window is very short and too restrictive for projects or exams.
- **C: No limit (any future date)** — Rejected. It avoids an arbitrary rule, but it leaves the date selector unbounded, allows very distant Bookings, and creates more edge cases.

### Default selected Slot (Q18)
- **B: Always today 08:00** — Rejected. It is predictable and easy to test, but later in the day it opens on a past Slot with an unusable action.
- **C: First Free Slot today across all Rooms** — Rejected. It highlights a possible Booking, but it depends on data, is less predictable, and needs an extra query.

## Consequences

- Availability is easy to display as Free/Booked per Room and Slot.
- Double-booking checks are simple: same Room + same date + same Slot start.
- Users cannot book partial hours or custom durations.
- The UI and tests must handle the current-time default Slot deterministically.
