# Spec Delta

## MODIFIED Requirements

### Requirement: Board size and navigation
The board SHALL start centered at 80% of its fitted size, with all rows and columns visible. After the first reveal, players SHALL be able to pan in any direction at every zoom level, including past all four board edges to reveal the surrounding space. Pan limits SHALL keep part of the board in reach. The board SHALL draw across the full window under the fixed controls. Players SHALL be able to pinch to zoom or use the board's Zoom in, Zoom out, and Fit board accessibility actions.

#### Scenario: Start a new round
- **WHEN** a fresh round opens at any difficulty, including from a result screen or after confirmation from a zoomed round
- **THEN** all cells are visible before the first reveal, with the board centered and no panning needed to see its edges.

#### Scenario: View the empty board
- **WHEN** a new board has finished entering and contains no reveals or flags
- **THEN** the localized Tap to begin prompt fades in over the center cells at a size proportional to the board width. It fades out when a cell is revealed or flagged. Dragging, pinching, and the accessibility zoom actions leave the starting view fixed until the first successful reveal.

#### Scenario: Drag past a board edge
- **WHEN** a player drags toward any edge from empty space or over cells, at either a fitted or enlarged zoom
- **THEN** the board follows the drag far enough to expose space beyond that edge. The controls stay fixed, part of the board remains reachable, and the drag does not reveal or flag cells.

#### Scenario: Enlarge an active board
- **WHEN** the player pinches or uses Zoom in until the board exceeds both viewport dimensions
- **THEN** the same board can be panned up, down, left, and right, including to the first and last rows and columns, while the header and controls remain reachable.

#### Scenario: Restore the complete board
- **WHEN** the player invokes Fit board from a zoomed or panned view using the board's accessibility actions
- **THEN** the board recenters at 80% of its fitted size without changing the round.

#### Scenario: Keep a zoomed-out view
- **WHEN** the player pinches inward within the regular zoom range or invokes the Zoom out accessibility action
- **THEN** the chosen scale stays in place down to 70% of the fitted size, including after the player releases a pinch.

#### Scenario: Stretch past the resting zoom limit
- **WHEN** the player pinches inward past 70% of the fitted size
- **THEN** the board meets increasing resistance, stops at 60%, and returns to 70% when the player releases the pinch. Zoom keeps the point under the fingers anchored wherever the camera bounds allow.

#### Scenario: Review an enlarged finished board
- **WHEN** the player closes the win results or the loss reveal finishes and the player zooms or pans the finished board
- **THEN** the viewport responds and the finished board remains available for inspection.

### Requirement: Round information and help
The translucent play header SHALL center the remaining mine count above the elapsed time between Back and the palette button. The reveal and flag selector SHALL float over the board at the bottom. Settings on the start screen SHALL provide localized Help and Statistics. Statistics SHALL show the current difficulty, round status, and safe-cell progress, plus attempts, wins, and best times for all difficulties.

#### Scenario: First visit
- **WHEN** a new player views a fresh Easy game and later opens Statistics from the start screen before making a move
- **THEN** the header shows 10 remaining mines and 00:00 elapsed during the round, and Statistics shows a ready round, 0 of 71 safe cells opened, and no best time for Easy.

#### Scenario: Expand the theme picker while playing
- **WHEN** the player opens and closes the theme picker during a round
- **THEN** the column opens beneath the palette button without shifting the board or camera. The counters stay visible and the running timer keeps counting.

### Requirement: Replace an active board
The app SHALL request confirmation when New Game from the start screen would replace an in-progress round. Moving the start-screen selector SHALL only set the next round's difficulty. Starting a new round from a ready or finished board SHALL take effect immediately.

#### Scenario: Cancel a difficulty change
- **WHEN** the player attempts to replace a paused Easy round with Hard from the start screen and dismisses the confirmation
- **THEN** the start screen stays open and Resume still opens the Easy board at its previous progress, input mode, and viewport.

#### Scenario: Confirm a difficulty change
- **WHEN** the player confirms replacing a paused Easy round with Hard from the start screen
- **THEN** a fresh Hard board appears fitted to the viewport with zero elapsed time and reveal mode selected.

### Requirement: Icon-led controls and overflow
The screen SHALL provide a visible reveal and flag selector with a clear selected state. The palette button SHALL be the right-side play header action. A Settings gear SHALL appear below the new-game actions exclusively on the start screen and open Language, Help, and Statistics. Icon controls SHALL expose localized accessible names and relevant selection or expansion state.

#### Scenario: Access secondary actions
- **WHEN** the player returns to the start screen and opens Settings
- **THEN** Language, Help, and Statistics are reachable, and selecting or dismissing settings does not replace the paused board.

#### Scenario: Identify the selected mode with a screen reader
- **WHEN** the player focuses the reveal and flag controls after selecting flag mode
- **THEN** the controls announce their functions in the selected language and indicate that flag mode is active.

### Requirement: Directional difficulty selector
The start screen and result controls SHALL offer left and right arrows to step through Easy, Medium, Hard, and Extreme in order. Difficulty labels and arrow descriptions SHALL use the selected language. A selection change SHALL slide the old and new labels horizontally in the direction of navigation. Disabled system animations SHALL make the label change immediate.

#### Scenario: Move to a harder difficulty
- **WHEN** the player presses the right arrow on Easy
- **THEN** Easy slides out to the left, Medium enters from the right, and New Game targets Medium.

#### Scenario: Move to an easier difficulty
- **WHEN** the player presses the left arrow on Medium
- **THEN** Medium slides out to the right, Easy enters from the left, and the left arrow is disabled at Easy.

#### Scenario: Reach the hardest difficulty
- **WHEN** Extreme is selected
- **THEN** the right arrow is disabled and the available left arrow steps back to Hard.
