# Session and Records Specification

## Purpose

Define what counts as play time, which progress resumes on launch, and how attempts, wins, and best times are recorded.

## Requirements

### Requirement: Foreground play time
Elapsed time SHALL count whole seconds of active play while the activity is started. It SHALL start at zero, pause when the activity stops, and stop at a win or loss.

#### Scenario: Leave an active round
- **WHEN** the player backgrounds the app with 20 seconds elapsed and returns a minute later
- **THEN** the timer resumes from the accumulated play time, excluding the minute spent in the background.

#### Scenario: Mark cells before starting
- **WHEN** the player places flags without opening a cell
- **THEN** the timer stays at zero.

### Requirement: Local session recovery
The app SHALL save the board, elapsed whole seconds, and difficulty records together after a board change, when starting a new board, and when the activity stops. On launch it SHALL resume the last readable saved round.

#### Scenario: Return after process restart
- **WHEN** the app restarts after an active round was saved
- **THEN** it restores the difficulty, mine layout, clues, opened cells, flags, round status, and saved seconds. Flag mode starts off in the newly created view model.

#### Scenario: No usable board snapshot
- **WHEN** the stored board is absent, has unreadable JSON, or has the wrong number of cells for its difficulty
- **THEN** the app starts a fresh Dễ board at zero seconds and loads any separately stored difficulty records.

### Requirement: Attempts, wins, and best times
The app SHALL keep independent records for each difficulty. The first successful reveal counts one attempt, including for an abandoned game. A win counts once and the shortest winning time is retained.

#### Scenario: Abandon a started round
- **WHEN** the player opens a cell on Dễ and then replaces the round before winning
- **THEN** the Dễ attempt count increases by one, its win count stays unchanged, and other difficulties' records stay unchanged.

#### Scenario: Improve a record and reopen the game
- **WHEN** a player with a previous best of 80 seconds wins the same difficulty in 65 seconds and later restores the finished round
- **THEN** the best time is 65 seconds and the win count includes that victory exactly once.

#### Scenario: Finish more slowly
- **WHEN** the player wins again in 90 seconds with a best time of 65 seconds
- **THEN** the win count increases and the best time remains 65 seconds.
