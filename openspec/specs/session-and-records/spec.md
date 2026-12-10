# Session and Records Specification

## Purpose

Define what counts as play time, which progress resumes on launch, and how attempts, wins, and best times are recorded.

## Requirements

### Requirement: Foreground play time
Elapsed time SHALL count whole seconds of active play while the activity is started and the round is open. It SHALL start at zero, pause when the activity stops or the app returns to the start screen, and stop at a win or loss.

#### Scenario: Leave an active round
- **WHEN** the player backgrounds the app with 20 seconds elapsed and returns a minute later
- **THEN** the timer resumes from the accumulated play time, excluding the minute spent in the background.

#### Scenario: Mark cells before starting
- **WHEN** the player places flags without opening a cell
- **THEN** the timer stays at zero.

#### Scenario: Pause on the start screen
- **WHEN** a player returns to the start screen during a match and resumes later
- **THEN** the elapsed time excludes time spent on the start screen, and the board and its progress are restored.

### Requirement: Local session recovery
The app SHALL save the board, elapsed whole seconds, and difficulty records together after a board change, when starting a new board, when leaving for the start screen, and when the activity stops. It SHALL save input mode changes and the unfinished round's zoom and pan after camera motion settles, when leaving the round, or when the activity stops. On launch the start screen SHALL offer Resume for a readable unfinished round with reveals or placed flags.

#### Scenario: Return after process restart
- **WHEN** the app restarts after an active round was saved and the player selects Resume
- **THEN** it restores the difficulty, mine layout, clues, opened cells, flags, round status, saved seconds, selected input mode, and saved camera view.

#### Scenario: Leave after changing only the input mode
- **WHEN** the player selects Reveal or Flag and leaves without making another board move
- **THEN** Resume selects that mode, including after a process restart.

#### Scenario: Resume a board without a saved input mode
- **WHEN** the unfinished board is readable and its input mode is absent or unreadable
- **THEN** Resume restores the board and progress in Reveal mode.

#### Scenario: Leave after moving only the camera
- **WHEN** the player pans or zooms, opens no more cells, and returns to the start screen or closes the app
- **THEN** the same round remembers the latest camera view.

#### Scenario: Leave during camera restoration
- **WHEN** the player leaves during the automatic resume move before moving the camera manually
- **THEN** the next Resume still targets the saved camera view.

#### Scenario: Resume a board without usable camera data
- **WHEN** the unfinished board is readable but its camera data is absent or invalid
- **THEN** Resume restores the board and progress at the centered starting view.

#### Scenario: Replace a saved round
- **WHEN** the player starts a new game that replaces a saved round
- **THEN** the new round uses its own centered starting view and its future saves belong to that round.

#### Scenario: No usable board snapshot
- **WHEN** the stored board is absent, has unreadable JSON, or has a cell count that matches neither its current preset nor a supported earlier board size
- **THEN** the app shows the start screen without Resume, selects Easy as the fallback, and loads any separately stored difficulty records and recent results.

#### Scenario: Resume a square board from an earlier version
- **WHEN** the player resumes a saved Easy, Medium, or Hard round that started on a square board
- **THEN** the app restores the square board and its progress. A new round of the same difficulty uses the current rectangular preset.

#### Scenario: Return after a finished round
- **WHEN** the app relaunches with a saved win or loss
- **THEN** it shows the start screen with the last played difficulty and retains the result in local history without offering Resume.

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

### Requirement: Recent completed matches
The app SHALL store the outcome, difficulty, completion date, and elapsed time of the five most recently completed rounds at each difficulty. The win screen SHALL show up to five entries for that win's difficulty, newest first and including the current win. Each row SHALL display the difficulty and outcome in the selected language, along with the date and elapsed time.

#### Scenario: Show a first win with earlier losses
- **WHEN** the player wins their first Medium round after two Medium losses and one Easy win
- **THEN** the Medium win screen shows the current win first, then the two Medium losses in completion order from newest to oldest. Each row shows Medium with its outcome, date, and elapsed time.

#### Scenario: Keep a bounded history without duplicates
- **WHEN** the player finishes a sixth Hard round and later recreates the activity or relaunches the app
- **THEN** local history contains the latest five Hard results exactly once each, with the oldest result evicted.

#### Scenario: Preserve existing aggregate records on upgrade
- **WHEN** an existing installation has attempts, wins, and best times without individual match history
- **THEN** its aggregate records remain available and the recent list starts collecting actual results as rounds finish.

#### Scenario: Abandon a round
- **WHEN** the player confirms replacing an unfinished round
- **THEN** that round has no recent match entry and existing attempt accounting still applies.
