## ADDED Requirements

### Requirement: Ordered background session saves
Snapshot encoding and persistence SHALL run off the gameplay thread. Session snapshots SHALL retain the existing layout and record formats, and recovery SHALL use the most recent saved board and its corresponding records.

#### Scenario: Save multiple moves in quick succession
- **WHEN** the player makes several moves or finishes a round while an older snapshot is still saving
- **THEN** the latest snapshot takes precedence and its board, timer, records, and history describe the same point in the session.
