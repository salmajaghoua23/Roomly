# Roomly Campus Room Booking - Prototype Specification

## Problem

Campus Rooms are double-booked and users do not have one clear view of who has a Room.
Students and Staff need to find `Free` Slots, create a `Booking`, and cancel a `Booking`
when plans change. Users often need a Room for a whole morning or afternoon; booking each
hour one by one is tedious and allows another User to take an hour in the middle.
Some Rooms are restricted to Staff.

## Solution

Roomly is a server-rendered Spring Boot prototype. It uses fixed demo identities instead
of authentication. A selected demo `User` can view availability, create Bookings
(including Multi-slot bookings), and cancel Bookings they own.

## User stories

1. As a `User`, I want to see each `Room` by date and fixed `Slot`, so that I can
   distinguish `Free` and `Booked` periods.
2. As a `User`, I want to book a Free Room within the `Booking horizon`, either for one
   `Slot` or as a Multi-slot booking of 1-4 consecutive `Slot`s in one go, so that the
   Room and the selected time Slots are reserved without a gap.
3. As a `Staff` member, I want to book a Staff-only room.
4. As a `Booking author`, I want to cancel my own Booking before the Slot starts.
5. As a `User`, I want to add an optional Purpose of at most 100 characters.
6. As a `User`, I want clear refusal feedback for actions that are not allowed.

## Decisions

- Demo identity: fixed Users with `Student` or `Staff` Role; no login.
- Room catalogue: 6 fixed Rooms, 4 open and 2 Staff-only.
- Slots: 12 fixed, immutable one-hour windows from 08:00-09:00 to 19:00-20:00.
- Multi-slot booking (ADRs 0005-0010): one action creates one `Booking` per selected
  `Slot` for the same Room and date, from a start `Slot` and a duration of 1-4 hours.
  Selected `Slot`s must be consecutive and must not cross 20:00; all Bookings are
  created in one transaction or none. A global hours selector applies to the next
  booking action. Display and cancellation remain per `Booking`/`Slot`, and one
  `Purpose` applies to every `Booking` created by the action.
- Booking horizon: today through 30 days from today, inclusive.
- Purpose: optional, maximum 100 characters; for a Multi-slot booking, one input
  applies to every `Booking` created by the action.
- Cancellation: only the Booking author, before the Slot starts; each `Booking` created
  by a Multi-slot booking is cancelled separately.
- Persistence: in-memory H2; seed data is recreated at startup.
- Double booking:
  - one Booking per Room, date, and Slot;
  - one Booking per User, date, and Slot;
  - a Multi-slot booking is refused if any selected `Slot` conflicts.
- UI and server: availability, authorization, validation, refusal messages, and
  Multi-slot booking atomicity are enforced on the server.
- Out of scope: real authentication, room administration, closures, custom/free-form
  durations or durations beyond 1-4 `Slot`s, recurring bookings, notifications,
  persistent storage, and equipment management.

## Refusal behavior

The system must refuse unknown Users, missing or invalid selections, invalid Slots,
dates outside the Booking horizon, started Slots, Room and User conflicts, Staff-only
Room access for Students, purposes longer than 100 characters, cancellation by a
non-author or after start, missing Bookings, and concurrent database conflicts.
For a Multi-slot booking, the server must validate every selected `Slot` before saving
any `Booking`; it must also refuse a duration outside 1-4 hours, non-consecutive
`Slot`s, a block crossing 20:00, and any selected `Slot` that would break an existing
rule. Any refusal of a Multi-slot booking must roll back the whole action, create no
Booking, and return one clear UI message.
Each refusal must create no Booking and return a clear UI message.

## Acceptance

- The 6 seeded Rooms and demo Users are visible.
- The day page shows every Room by all 12 Slots.
- Booking and cancellation work through the web form.
- A User can book 1-4 consecutive `Slot`s in one Multi-slot booking action using the
  hours selector.
- A Multi-slot booking creates one `Booking` per selected `Slot`, shows each as `Booked`,
  and cancels each separately.
- Any refusal during a Multi-slot booking creates no `Booking` and returns one clear
  message.
- Staff-only and ownership rules cannot be bypassed by forged requests.
- H2 constraints and concurrency tests prevent Double booking.
- The suite passes under Maven.
