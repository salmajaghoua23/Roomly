# ADR 0001: Demo user identity without login

- Status: Accepted
- Date: 2026-12-14

## Context

The brief requires that people can see who has a room, book rooms, cancel bookings, and that some special rooms are restricted. The project also requires an easy-to-use flow and a small scope (4-6 user stories). Real accounts would add authentication, session management, and account administration.

## Decision

Roomly does not use login. The UI provides a fixed selector of demo Users. Each User has a name and a Role (`Student` or `Staff`). The client sends only a `userId` (plus booking fields). The server resolves the User from the fixed demo list and derives the Role and display name; unknown users are rejected.

Authorization rules use the resolved User:
- Only `Staff` can book a Staff-only room.
- Only the Booking author can cancel a Booking.

The system records this as a trust-based campus prototype, not a secure identity system: a person can impersonate another demo User by selecting them.

## Consequences

- Booking and cancellation remain easy and testable without account setup.
- The "who has the room" and author-only cancellation rules can be demonstrated.
- There is no protection against impersonation or malicious request forgery beyond server-side rule checks.
- A future production version would replace demo Users with real authentication and persistent user accounts.
