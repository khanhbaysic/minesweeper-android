# Play Screen Delta

## MODIFIED Requirements

### Requirement: Board size and navigation
The board SHALL start centered and fitted within the available width and height, with all rows and columns visible. Players SHALL be able to pinch to zoom, pan independently on each overflowing axis, and use Zoom in, Zoom out, and Fit board from the three-dot menu. The board SHALL stay clipped to its viewport while the controls stay fixed.

#### Scenario: Start a new round
- **WHEN** a fresh round opens at any difficulty, including from a result screen or after confirmation from a zoomed round
- **THEN** all cells are visible before the first reveal, with the board centered and no panning needed to see its edges.

#### Scenario: Enlarge an active board
- **WHEN** the player pinches or uses Zoom in until the board exceeds both viewport dimensions
- **THEN** the same board can be panned up, down, left, and right, including to the first and last rows and columns, while the header and controls remain reachable.

#### Scenario: Restore the complete board
- **WHEN** the player chooses Fit board from an enlarged and panned view
- **THEN** the viewport recenters and shows every cell without changing the round.

#### Scenario: Review an enlarged finished board
- **WHEN** the player closes the win results or the loss reveal finishes and the player zooms or pans the finished board
- **THEN** the viewport responds and the finished board remains available for inspection.

### Requirement: Replace an active board
The app SHALL request confirmation before replacing an in-progress round, whether New Game is chosen on the start screen or the player starts a round from the play screen. Moving the start-screen selector SHALL only set the next round's difficulty. Starting a new round from a ready or finished board SHALL take effect immediately.

#### Scenario: Cancel a difficulty change
- **WHEN** the player attempts to replace a paused Easy round with Hard from the start screen and dismisses the confirmation
- **THEN** the start screen stays open and Resume still opens the Easy board at its previous progress, input mode, and viewport.

#### Scenario: Confirm a difficulty change
- **WHEN** the player confirms a change from Easy to Hard during play or while the Easy round is paused
- **THEN** a fresh Hard board appears fitted to the viewport with zero elapsed time and reveal mode selected.

### Requirement: Result and board review
A won board SHALL display a win panel with the completed round's difficulty and recent match results, followed by a Close button. Close SHALL replace the panel with the difficulty selector and New Game. A lost board SHALL offer the difficulty selector and New Game after the mine reveal, without a recent-results panel. Both outcomes SHALL keep the finished board available for read-only inspection.

#### Scenario: Close the win results
- **WHEN** a player wins and then selects Close under the recent matches
- **THEN** the result list disappears, the selector starts at the completed round's difficulty, and New Game starts a fresh round at the currently selected difficulty.

#### Scenario: Inspect a loss
- **WHEN** a mine is opened and the loss reveal finishes
- **THEN** all mines are visible, the detonated mine is red, incorrect flags are marked, and the player sees the next-round controls.

## ADDED Requirements

### Requirement: Start screen and return arrow
The app SHALL open to a start screen with the Minesweeper app icon, a difficulty selector, and New Game. The app SHALL expose Resume for an unfinished round with progress. The play screen and both result states SHALL show a localized top-left Back arrow that returns directly to the start screen, including while the win results or loss reveal are visible.

#### Scenario: Launch without a round
- **WHEN** the app is opened without a resumable round
- **THEN** the start screen shows the app icon, the selector with Easy on a fresh installation, and New Game.

#### Scenario: Return while playing
- **WHEN** the player chooses Back on an in-progress board
- **THEN** the start screen appears and Resume remains available for that board.

#### Scenario: Return from a result
- **WHEN** the player chooses Back while the win results or loss reveal are visible
- **THEN** the start screen appears without requiring Close or waiting for the reveal to end.

### Requirement: Directional difficulty selector
The start screen and result controls SHALL offer left and right arrows to step through Easy, Medium, and Hard in order. Difficulty labels and arrow descriptions SHALL use the selected language. A selection change SHALL slide the old and new labels horizontally in the direction of navigation. Disabled system animations SHALL make the label change immediate.

#### Scenario: Move to a harder difficulty
- **WHEN** the player presses the right arrow on Easy
- **THEN** Easy slides out to the left, Medium enters from the right, and New Game targets Medium.

#### Scenario: Move to an easier difficulty
- **WHEN** the player presses the left arrow on Medium
- **THEN** Medium slides out to the right, Easy enters from the left, and the left arrow is disabled at Easy.

#### Scenario: Reach the hardest difficulty
- **WHEN** Hard is selected
- **THEN** the right arrow is disabled and the available left arrow steps back to Medium.

### Requirement: Radial mine reveal on loss
On a loss, the detonated mine SHALL be visible immediately on a red cell. Other mines SHALL become visible as an expanding circle in board coordinates reaches them, ordered by distance from the detonated mine. The board SHALL reject reveal and flag input as soon as the loss begins. With system animations disabled, the final board SHALL appear immediately.

#### Scenario: Reveal mines outward from the impact
- **WHEN** a loss occurs with mines at different distances from the detonation
- **THEN** the origin appears red first, closer mines appear before farther mines, and mines at the same distance appear together.

#### Scenario: Detonate a mine via a numbered clue
- **WHEN** opening neighbors from a clue detonates a mine
- **THEN** the red cell and the center of the reveal are the actual mine, and the player can see the origin on a zoomed board.

#### Scenario: Finish without animation
- **WHEN** the player loses with system animations disabled
- **THEN** the board shows the red detonation, all mines, and incorrect flags immediately, and the next-round controls are available.

### Requirement: Vibrant round screen palette
The start, play, and result screens SHALL use a vibrant cobalt accent adapted to light and dark appearances, including the primary action and covered tiles. Clues and text SHALL remain legible, and the detonated cell SHALL be visibly red in either appearance.

#### Scenario: Inspect both appearances
- **WHEN** a player opens the start screen and reviews a lost board in each appearance
- **THEN** the primary action and covered tiles use the blue accent, clue text is legible, and the red detonation is distinct from other cell states.
