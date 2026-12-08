# Session and Records Delta

## MODIFIED Requirements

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
The app SHALL save the board, elapsed whole seconds, and difficulty records together after a board change, when starting a new board, when leaving for the start screen, and when the activity stops. On launch the start screen SHALL offer Resume for a readable unfinished round with reveals or placed flags.

#### Scenario: Return after process restart
- **WHEN** the app restarts after an active round was saved and the player selects Resume
- **THEN** it restores the difficulty, mine layout, clues, opened cells, flags, round status, and saved seconds. Flag mode starts off in the newly created view model.

#### Scenario: No usable board snapshot
- **WHEN** the stored board is absent, has unreadable JSON, or has the wrong number of cells for its difficulty
- **THEN** the app shows the start screen without Resume, selects Easy as the fallback, and loads any separately stored difficulty records and recent results.

#### Scenario: Return after a finished round
- **WHEN** the app relaunches with a saved win or loss
- **THEN** it shows the start screen with the last played difficulty and retains the result in local history without offering Resume.

## ADDED Requirements

### Requirement: Recent completed matches
The app SHALL store the outcome, difficulty, completion date, and elapsed time of the five most recently completed rounds at each difficulty. The win screen SHALL show up to five entries for that win's difficulty, newest first and including the current win. The list SHALL distinguish wins and losses and use the selected language.

#### Scenario: Show a first win with earlier losses
- **WHEN** the player wins their first Medium round after two Medium losses and one Easy win
- **THEN** the Medium win screen shows the current win first, then the two Medium losses in completion order from newest to oldest, with a date, time, and outcome on each row.

#### Scenario: Keep a bounded history without duplicates
- **WHEN** the player finishes a sixth Hard round and later recreates the activity or relaunches the app
- **THEN** local history contains the latest five Hard results exactly once each, with the oldest result evicted.

#### Scenario: Preserve existing aggregate records on upgrade
- **WHEN** an existing installation has attempts, wins, and best times without individual match history
- **THEN** its aggregate records remain available and the recent list starts collecting actual results as rounds finish.

#### Scenario: Abandon a round
- **WHEN** the player confirms replacing an unfinished round
- **THEN** that round has no recent match entry and existing attempt accounting still applies.
