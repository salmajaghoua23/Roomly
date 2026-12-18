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

## Options considered and rejected

### Identity (Q1)
- **B: Simple login/accounts** — Rejected. It would solve trust and cancellation ownership, but it adds scope (accounts, sessions, and Role/account management) and is less easy to use for the first slice.
- **C: Name + email confirmation (no account, cancellation via matching email/link)** — Rejected. It is a middle ground for cancellation ownership, but it adds email/secret-token complexity without solving Staff-only room authorization.

### Booking and cancellation request payload (Q17)
- **B: Client sends `userId` + `role`** — Rejected. The Role would come from the browser, so a forged request could claim `Staff` and book a Staff-only room.
- **C: Client sends name and Role as free text** — Rejected. It contradicts the fixed demo User selector and reintroduces typos.

## Consequences

- Booking and cancellation remain easy and testable without account setup.
- The "who has the room" and author-only cancellation rules can be demonstrated.
- There is no protection against impersonation or malicious request forgery beyond server-side rule checks.
- A future production version would replace demo Users with real authentication and persistent user accounts.
