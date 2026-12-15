# Roomly Campus Room Booking - Prototype Specification

## Problem

Campus Rooms are double-booked and users do not have one clear view of who has a Room.
Students and Staff need to find `Free` Slots, create a `Booking`, and cancel a `Booking`
when plans change. Some Rooms are restricted to Staff.

## Solution

Roomly is a server-rendered Spring Boot prototype. It uses fixed demo identities instead
of authentication. A selected demo `User` can view availability, create Bookings, and
cancel Bookings they own.

## User stories

1. As a `User`, I want to see each `Room` by date and fixed `Slot`, so that I can
   distinguish `Free` and `Booked` periods.
2. As a `User`, I want to book a Free Room within the `Booking horizon`, so that the
   Room and my time Slot are reserved.
3. As a `Staff` member, I want to book a Staff-only room.
4. As a `Booking author`, I want to cancel my own Booking before the Slot starts.
5. As a `User`, I want to add an optional Purpose of at most 100 characters.
6. As a `User`, I want clear refusal feedback for actions that are not allowed.

## Decisions

- Demo identity: fixed Users with `Student` or `Staff` Role; no login.
- Room catalogue: 6 fixed Rooms, 4 open and 2 Staff-only.
- Slots: 12 fixed, immutable one-hour windows from 08:00-09:00 to 19:00-20:00.
- Booking horizon: today through 30 days from today, inclusive.
- Purpose: optional, maximum 100 characters.
- Cancellation: only the Booking author, before the Slot starts.
- Persistence: in-memory H2; seed data is recreated at startup.
- Double booking:
  - one Booking per Room, date, and Slot;
  - one Booking per User, date, and Slot.
- UI and server: availability, authorization, validation, and refusal messages are
  enforced on the server.
- Out of scope: real authentication, room administration, closures, custom durations,
  recurring bookings, notifications, persistent storage, and equipment management.

## Refusal behavior

The system must refuse unknown Users, missing or invalid selections, invalid Slots,
dates outside the Booking horizon, started Slots, Room and User conflicts, Staff-only
Room access for Students, purposes longer than 100 characters, cancellation by a
non-author or after start, missing Bookings, and concurrent database conflicts.
Each refusal must create no Booking and return a clear UI message.

## Acceptance

- The 6 seeded Rooms and demo Users are visible.
- The day page shows every Room by all 12 Slots.
- Booking and cancellation work through the web form.
- Staff-only and ownership rules cannot be bypassed by forged requests.
- H2 constraints and concurrency tests prevent Double booking.
- The suite passes under Maven.
