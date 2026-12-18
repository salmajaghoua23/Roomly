# ADR 0010: Multi-slot duration UI

- Status: Accepted
- Date: 2026-12-18

## Context

ADR 0004 keeps the `Slot` board as the day view. The change request asks for several hours to be booked in one go, while staying simple.

## Decision

The booking UI adds one hours selector with values 1 to 4 near the existing date and User controls. Each Free `Slot` cell uses the selected duration with that `Slot` as the start of a Multi-slot booking action.

The duration applies to the next booking action. No grouped `Slot` selection UI is introduced.

## Options considered and rejected

- Morning/afternoon buttons were rejected because they hard-code ranges and do not support arbitrary 1-4 hour blocks.
- Start/end tile picking was rejected because it adds richer interactive state than needed for the `Slot` board.

## Consequences

- A User can book a contiguous block directly from the existing `Slot` board.
- Only one additional control is needed.
- The selected duration is global to the page, so the UI must make it clear that it applies to the next booking action.
