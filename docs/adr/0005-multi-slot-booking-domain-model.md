# ADR 0005: Multi-slot booking domain model

- Status: Accepted
- Date: 2026-12-18

## Context

The change request asks to book a Room for several hours in one go, because booking each hour one by one is tedious and another User could take an hour in the middle. It must stay simple and the existing rules must still apply.

## Decision

A `Booking` remains a reservation of one Room by one User for one date and one `Slot`.

A Multi-slot booking is a single booking action that creates one `Booking` per selected `Slot`. The action is accepted only if the whole set of Bookings can be created; otherwise the action is refused and no Booking is created by that action.

This supersedes the part of ADR 0002 that required booking a longer period through separate one-click-per-`Slot` actions. The fixed 1-hour `Slot` grid itself remains unchanged.

## Options considered and rejected

- A single `Booking` covering a contiguous range of `Slot`s was rejected because it would break the existing one-`Slot` Booking definition and Double booking constraint model.
- A separate booking group concept was rejected because it would add a new domain concept and persistence structure not needed for the change request.

## Consequences

- The existing `Booking` definition, per-`Slot` uniqueness rules, and day view model remain valid.
- Multi-hour booking is an action-level concept, not a new persistent domain entity.
- The server must create all Bookings for the action in one transaction, using the existing database uniqueness constraints as the final Double booking guarantee.
- A conflict on any selected `Slot` must be translated into one clear refusal message.
