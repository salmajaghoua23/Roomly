# ADR 0009: Purpose for multi-slot booking

- Status: Accepted
- Date: 2026-12-18

## Context

`Purpose` is optional and limited to 100 characters. A Multi-slot booking creates one `Booking` per selected `Slot`, and booking several hours should remain a single simple action.

## Decision

A Multi-slot booking has one `Purpose` input. The same Purpose is stored on every `Booking` created by the action. The existing maximum of 100 characters applies once to that input.

## Options considered and rejected

- Per-`Slot` Purpose inputs were rejected because they add UI complexity to the single booking action.
- Storing Purpose only on the first `Slot` was rejected because it produces inconsistent Booking details for the same Multi-slot booking.

## Consequences

- The booking flow keeps one Purpose field for the whole multi-hour action.
- All Bookings created by the action show the same Purpose in the day view.
- The existing Purpose validation and refusal behavior are unchanged.
