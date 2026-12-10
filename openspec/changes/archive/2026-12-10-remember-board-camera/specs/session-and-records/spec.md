# Spec Delta

## MODIFIED Requirements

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
