# Play Screen Delta

## MODIFIED Requirements

### Requirement: Result and board review
A won board SHALL display a win panel with the completed round's difficulty and recent match results, followed by a Close button. Close SHALL replace the panel with the difficulty selector and New Game. A lost board SHALL fade in the difficulty selector and New Game after the mine reveal and zoom-out. The loss layout SHALL reserve the controls' space while they are hidden so the board does not shift when they appear. Both outcomes SHALL keep the finished board available for read-only inspection.

#### Scenario: Close the win results
- **WHEN** a player wins and then selects Close under the recent matches
- **THEN** the result list disappears, the selector starts at the completed round's difficulty, and New Game starts a fresh round at the currently selected difficulty.

#### Scenario: Inspect a loss
- **WHEN** a mine is opened and the loss reveal finishes
- **THEN** all mines are visible, the detonated mine is red, incorrect flags are marked, and the next-round controls appear in their reserved space without shifting the board.

#### Scenario: Reach the next-round controls in portrait
- **WHEN** the loss reveal has finished or the player has closed the win results and the portrait viewport has extra vertical space
- **THEN** the difficulty selector and New Game sit just below the finished board, with the board and controls centered together in the content area. Extra space remains outside the group, away from the gap between the board and controls.

#### Scenario: Use the controls on a compact or wide screen
- **WHEN** the finished board is displayed in a shorter portrait viewport or a wide layout
- **THEN** the selector and New Game remain visible and usable, and the board stays available for zooming or panning. The existing side-by-side arrangement is retained in wide layouts.

## ADDED Requirements

### Requirement: Single detonation haptic
The round-ending mine SHALL trigger at most one brief haptic pulse when it detonates, subject to the device's available haptics and touch-feedback setting. The pulse SHALL be tied to the move that causes the loss, including when a numbered clue opens a mine.

#### Scenario: Open a mine directly or through a clue
- **WHEN** a playable move opens a mine and ends the round on a device with touch feedback enabled
- **THEN** the app requests one pulse immediately for the detonation. The other mines revealed by the wave trigger no loss pulse.

#### Scenario: Revisit a completed loss
- **WHEN** the player rotates the device, changes appearance, returns from the background, or revisits a finished loss
- **THEN** the detonation pulse does not repeat. A later loss in a new round can trigger its own single pulse.

#### Scenario: Play with touch feedback disabled
- **WHEN** a mine ends the round with system touch feedback disabled
- **THEN** the loss visuals proceed without vibration.

### Requirement: Mine appearance animation
During a fresh loss, each mine symbol SHALL briefly grow and settle as it becomes visible. The detonated cell SHALL turn red immediately, and the symbols SHALL still appear outward in the existing distance order. The animation SHALL respect the system animation setting and leave the final mine symbols stationary.

#### Scenario: Watch the mine reveal
- **WHEN** a loss shows a detonated mine and other mines at different distances
- **THEN** the first symbol animates on the red cell, each following symbol animates as the wave reaches it, and nearer mines appear before farther mines.

#### Scenario: Review or skip the motion
- **WHEN** the player views a finished board after the animation or loses with system animations disabled
- **THEN** the mines render at their final size, and the player can use the next-round controls.

### Requirement: Cell tap animation
Tapping a playable cell SHALL give it a brief press-and-release animation without shifting the board, changing the hit target, or delaying the tap action. A canceled press SHALL return the cell to its normal appearance. The animation SHALL respect the system animation setting.

#### Scenario: Tap a cell
- **WHEN** the player taps a cell to reveal it, flag it in flag mode, or act on a numbered clue
- **THEN** the tapped tile responds visibly and settles while the existing action takes effect immediately.

#### Scenario: Start a pan or pinch on a cell
- **WHEN** a touch on a cell turns into a board gesture
- **THEN** the press feedback clears, the tile settles, and the gesture neither activates a cell nor animates it as a completed tap.

#### Scenario: Play with animations disabled
- **WHEN** a player taps a cell with system animations disabled
- **THEN** the normal cell action still takes effect immediately, with no press motion.

### Requirement: Safe-cell reveal animation
Newly opened safe cells SHALL fade into their revealed appearance, including their clues. An opening that reveals multiple cells SHALL stagger the animation outward from the tapped cell. The animation SHALL honor Android's animation setting.

#### Scenario: Reveal cells on a first tap or matching chord
- **WHEN** a player opens the first cell or opens neighbors by tapping a clue with a matching flag count
- **THEN** the newly opened cells fade into view outward from the tapped cell, with all game actions and clues available immediately.

### Requirement: Detonation screen motion
The first detonation that ends a round SHALL cause one brief lateral screen shake. A zoomed or panned board SHALL smoothly recenter and fit all cells during the mine reveal. With system animations disabled, the full board and available result controls SHALL appear immediately.

#### Scenario: Lose while zoomed in
- **WHEN** a direct tap or an incorrect chord detonates a mine on a zoomed board
- **THEN** the view briefly shakes, then settles at a centered full-board fit before the next-round controls fade in.

### Requirement: Screen fades
The app SHALL fade between the start screen and board and when showing or dismissing the win history. The outgoing content SHALL stop accepting input when the transition begins. The fades SHALL honor Android's animation setting.

#### Scenario: Return to and resume a round
- **WHEN** a player goes to the start screen and resumes an in-progress round
- **THEN** the active screen fades in and the round retains its progress.

### Requirement: English and Vietnamese typography
The app SHALL render its English and Vietnamese UI text and board clues with the supplied Product Sans Medium font. The mine counter, timer, and match times SHALL use fixed-width digits.

#### Scenario: Switch the interface language
- **WHEN** the player switches between English and Vietnamese
- **THEN** the selected language uses the same UI typeface and its accented characters remain readable.
