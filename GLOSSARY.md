# Glossary

Canonical domain terms for Roomly. UI is in English and code uses these terms.

## User
A fixed demo identity that can create and cancel bookings. A User is not an authenticated account and has no password.

## Role
The access level of a User. Allowed values: `Student` and `Staff`.

## Student
A `Role` for campus students. A Student can book rooms that are not Staff-only rooms and can cancel only their own bookings.

## Staff
A `Role` for teachers and administrative personnel. A Staff member can book any room, including Staff-only rooms, and can cancel only their own bookings.

## Room
A bookable campus space identified by a name, building/floor location, and capacity. A Room is either open to all Users or Staff-only.

## Staff-only room
A Room that can be booked only by a User with the `Staff` Role. The UI shows a disabled "Book" action with "Staff only" for a Student, and the server rejects forged requests.

## Booking
A reservation of one Room by one User for one date and one Slot. A Booking may include an optional purpose. A Booking is owned by the User who created it.

## Multi-slot booking
A single booking action that creates one `Booking` per selected `Slot`. The selected Slots must be consecutive, on the same date and in the same Room, and the action is limited to 1-4 Slots. The action is accepted only when all Bookings can be created; otherwise the whole action is refused and no Booking is created by that action.

## Slot
A fixed, immutable 1-hour time window in the daily schedule. Slots are the same for every Room and every day: 08:00-09:00, 09:00-10:00, ..., 19:00-20:00 (12 slots). A Slot is half-open: 08:00-09:00 ends at 09:00 and does not overlap 09:00-10:00.

## Free
The availability state of a Room for a selected date and Slot when no Booking exists for that Room/date/Slot.

## Booked
The availability state of a Room for a selected date and Slot when a Booking exists for that Room/date/Slot. The schedule shows the Booking time, Room, and User name.

## Booking horizon
The allowed date range for creating a Booking: from today through 30 days from today, inclusive. Dates outside this range are rejected by the server.

## Double booking
An invalid conflict. It includes: (1) two Bookings for the same Room, date, and Slot; and (2) two overlapping Bookings for the same User on the same date and Slot, even in different Rooms. The server rejects double bookings and the database enforces uniqueness. A Multi-slot booking is refused if any selected Slot would create a Double booking.

## Booking author
The User who created a Booking. Only the Booking author can cancel that Booking, and only before the Slot starts.

## Purpose
An optional short text attached to a Booking that describes why the Room is needed. In a Multi-slot booking, the same Purpose applies to each Booking created by the action. Purpose is shown with Booking details when present.
