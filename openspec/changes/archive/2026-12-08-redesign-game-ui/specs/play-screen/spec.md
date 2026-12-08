# Play Screen Delta

## MODIFIED Requirements

### Requirement: Board input
The screen SHALL support tap to reveal and long press to toggle a flag. Flag mode SHALL make taps on covered cells toggle flags while retaining the numbered-cell action on opened clues. Dragging or pinching the board SHALL leave cells unchanged.

#### Scenario: Switch between flagging and opening
- **WHEN** the player enables flag mode and taps a covered cell twice with flags available
- **THEN** the first tap places a flag and the second removes it. The cell stays covered.

#### Scenario: Inspect a cell with accessibility services
- **WHEN** a player focuses a cell
- **THEN** its description in the selected language gives its one-based row and column and its visible state, including the clue for a revealed numbered cell.

#### Scenario: Drag or pinch across playable cells
- **WHEN** the player starts a drag or pinch over a covered or revealed cell in either input mode
- **THEN** the gesture does not reveal a cell, toggle a flag, open neighbors, or start the timer on a ready board.

### Requirement: Board size and navigation
The board SHALL start centered and fitted within the available width and height, with all rows and columns visible. Players SHALL be able to pinch to zoom, pan independently on each overflowing axis, and use Zoom in, Zoom out, and Fit board from the three-dot menu. The board SHALL stay clipped to its viewport while the controls stay fixed.

#### Scenario: Start a new round
- **WHEN** a fresh round opens at any difficulty, including a replay or confirmed difficulty change from a zoomed round
- **THEN** all cells are visible before the first reveal, with the board centered and no panning needed to see its edges.

#### Scenario: Enlarge an active board
- **WHEN** the player pinches or uses Zoom in until the board exceeds both viewport dimensions
- **THEN** the same board can be panned up, down, left, and right, including to the first and last rows and columns, while the header and controls remain reachable.

#### Scenario: Restore the complete board
- **WHEN** the player chooses Fit board from an enlarged and panned view
- **THEN** the viewport recenters and shows every cell without changing the round.

#### Scenario: Review an enlarged finished board
- **WHEN** the player dismisses the result dialog and zooms or pans the finished board
- **THEN** the viewport responds and the finished board remains available for inspection.

### Requirement: Round information and help
The play screen SHALL display remaining mines and elapsed time as icons with numeric values. The three-dot menu SHALL provide help and statistics in the selected language. Statistics SHALL show current difficulty, round status, and safe-cell progress, plus attempts, wins, and best times for all difficulties.

#### Scenario: First visit
- **WHEN** a new player views a fresh Easy game
- **THEN** the header shows 10 remaining mines and 00:00 elapsed, and the statistics view shows a ready round, 0 of 71 safe cells opened, and no best time for Easy.

### Requirement: Replace an active board
The screen SHALL request confirmation before starting a new round or changing difficulty during play. Starting a new round from a ready or finished board SHALL take effect immediately.

#### Scenario: Cancel a difficulty change
- **WHEN** the player selects Hard from the difficulty chooser during an Easy round and dismisses the confirmation
- **THEN** the Easy round continues with the same board, progress, input mode, and viewport.

#### Scenario: Confirm a difficulty change
- **WHEN** the player confirms a change from Easy to Hard during play
- **THEN** a fresh Hard board appears fitted to the viewport with zero elapsed time and reveal mode selected.

## ADDED Requirements

### Requirement: Icon-led controls and overflow
The screen SHALL provide a visible reveal and flag selector with a clear selected state. The three-dot menu SHALL provide new game, difficulty, board view controls, appearance, language, help, and statistics. Icon controls SHALL have localized accessible names, with selection state exposed for the active input mode.

#### Scenario: Access secondary actions
- **WHEN** the player opens the three-dot menu on the play screen
- **THEN** they can reach each secondary action while the mine count, timer, and input mode have dedicated places on the play screen.

#### Scenario: Identify the selected mode with a screen reader
- **WHEN** the player focuses the reveal and flag controls after selecting flag mode
- **THEN** the controls announce their functions in the selected language and indicate that flag mode is active.
