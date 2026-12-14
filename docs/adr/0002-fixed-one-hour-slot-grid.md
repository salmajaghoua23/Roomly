# ADR 0002: Fixed one-hour slot grid

- Status: Accepted
- Date: 2026-12-14

## Context

The brief asks for a simple way to see what is free, book it, and avoid double bookings. Free-form start/end times make overlap rules, UI selection, and tests more complex. The day view must be easy to use.

## Decision

Roomly uses fixed 1-hour Slots, identical for every Room and every day:
- 08:00-09:00 through 19:00-20:00 (12 Slots per day).
- Slots are half-open intervals: a Slot ending at 09:00 does not overlap the 09:00-10:00 Slot.

A Booking is for one date and one Slot. Booking a longer period means creating multiple Bookings (one click per Slot). The day page defaults to today and the next upcoming Slot; after 20:00 it defaults to tomorrow 08:00. The booking horizon is today through 30 days inclusive. Public holidays and exceptional closures are out of scope.

The `Slot` concept is modeled as an immutable value object; a Booking stores the date and Slot start time, and the end time is derived.

## Consequences

- Availability is easy to display as Free/Booked per Room and Slot.
- Double-booking checks are simple: same Room + same date + same Slot start.
- Users cannot book partial hours or custom durations.
- The UI and tests must handle the current-time default Slot deterministically.
