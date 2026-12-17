# Play Screen Specification

## Purpose

Describe how players operate and inspect the board in the Android game.

## Requirements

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
- **THEN** the header shows 10 remaining mines and 00:00 elapsed during the round, and Statistics shows a ready round, 0 of 98 safe cells opened, and no best time for Easy.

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

### Requirement: Result and board review
The result panels SHALL have translucent backgrounds and keep the finished board available for inspection. Close SHALL morph the win panel into the difficulty selector and New Game. A loss SHALL morph the reveal and flag selector directly into the replay panel after the mine reveal and zoom-out. The replay panel SHALL occupy reserved space.

#### Scenario: Celebrate a win
- **WHEN** the player wins the round
- **THEN** the camera settles on the full board. You Win! fades in at the center of the board for one second. The reveal and flag selector then morphs into recent matches as the title fades out and moves to the top center of the panel.

#### Scenario: Close the win results
- **WHEN** a player wins and then selects Close under the recent matches
- **THEN** the matches panel changes size and position into the replay controls over about half a second, and New Game starts a fresh round at the selected difficulty.

#### Scenario: Inspect a loss
- **WHEN** a mine is opened and the loss reveal finishes
- **THEN** all mines are visible, the detonated mine uses a rounded red highlight, incorrect flags are marked, and the reveal and flag selector morphs into the replay controls without shifting the board.

#### Scenario: Pan the finished board behind the controls
- **WHEN** a player pans the board under the difficulty selector and New Game after a loss or after closing the win results
- **THEN** the board is visible through the shared background and both controls remain readable and usable.

#### Scenario: Show results with motion disabled
- **WHEN** a round ends or the player closes recent matches with Android animations disabled
- **THEN** the next panel appears in its final position without movement. The victory announcement still displays for one second before recent matches appear.

#### Scenario: Reach the next-round controls in portrait
- **WHEN** the loss reveal has finished or the player has closed the win results and the portrait viewport has extra vertical space
- **THEN** the difficulty selector and New Game sit just below the finished board, with the board and controls centered together in the content area. Extra space remains outside the group, away from the gap between the board and controls.

#### Scenario: Use the controls on a compact or wide screen
- **WHEN** the finished board is displayed in a shorter portrait viewport or a wide layout
- **THEN** the selector and New Game remain visible and usable, and the board stays available for zooming or panning. The existing side-by-side arrangement is retained in wide layouts.

### Requirement: Icon-led controls and overflow
The screen SHALL provide a visible reveal and flag selector with a clear selected state. The palette button SHALL be the right-side play header action. A Settings gear SHALL appear below the new-game actions exclusively on the start screen and open Language, Help, and Statistics. Icon controls SHALL expose localized accessible names and relevant selection or expansion state.

#### Scenario: Access secondary actions
- **WHEN** the player returns to the start screen and opens Settings
- **THEN** Language, Help, and Statistics are reachable, and selecting or dismissing settings does not replace the paused board.

#### Scenario: Identify the selected mode with a screen reader
- **WHEN** the player focuses the reveal and flag controls after selecting flag mode
- **THEN** the controls announce their functions in the selected language and indicate that flag mode is active.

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

### Requirement: Radial mine reveal on loss
On a loss, the detonated mine SHALL appear immediately on a rounded red highlight inset within its cell. The other mine symbols SHALL appear outward at a steady speed scaled to the board, without a shockwave ring. The board SHALL lock reveal and flag input immediately. With system animations disabled, the final board SHALL appear immediately.

#### Scenario: Reveal mines outward from the impact
- **WHEN** a loss occurs with mines at different distances from the detonation
- **THEN** the red highlight appears first, and other mines appear in groups based on their distance from the origin.

#### Scenario: Reach distant mines on a large board
- **WHEN** a loss on Hard or Extreme leaves mines at different distances near the far edge
- **THEN** the wave continues to reveal them in distance order through the farthest mine and reaches the farthest corner within 1.1 seconds at normal animation speed.

#### Scenario: Detonate a mine via a numbered clue
- **WHEN** opening neighbors from a clue detonates a mine
- **THEN** the red cell and the center of the reveal are the actual mine, and the player can see the origin on a zoomed board.

#### Scenario: Finish without animation
- **WHEN** the player loses with system animations disabled
- **THEN** the board shows the red detonation, all mines, and incorrect flags immediately, and the next-round controls are available.

### Requirement: Single detonation haptic
The round-ending mine SHALL request one strong 100 ms vibration at detonation, subject to the device's available haptics and touch-feedback setting. The pulse SHALL be tied to the move that causes the loss, including when a numbered clue opens a mine.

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
During a fresh loss, each mine symbol SHALL quickly grow from its center at the same speed as an opening safe cell. The detonated cell SHALL show its red highlight immediately. The animation SHALL respect the system animation setting and leave the final mine symbols stationary.

#### Scenario: Watch the mine reveal
- **WHEN** a loss shows a detonated mine and other mines at different distances
- **THEN** the first symbol animates on the red highlight, each following symbol animates as the wave reaches it, and nearer mines appear before farther mines.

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

#### Scenario: Place a flag
- **WHEN** the player adds a flag by long-pressing a covered cell or tapping it in flag mode
- **THEN** the flagged tile and its symbol grow from the center with the same duration and easing as a single revealed cell. With system animations disabled, the flag appears at its final size immediately.

#### Scenario: Play with animations disabled
- **WHEN** a player taps a cell with system animations disabled
- **THEN** the normal cell action still takes effect immediately, with no press motion.

### Requirement: New board entrance
Starting a new round SHALL expand the accent field from the bottom-left as a single seamless shape. Cell actions SHALL become available when the wave finishes. Resumed rounds SHALL keep the existing board visible. With Android animations disabled, a new board SHALL appear at its final size with cell actions available immediately.

#### Scenario: Start a new game
- **WHEN** the player selects New Game at any difficulty
- **THEN** a continuous wave covers the board from bottom-left to top-right in roughly eight tenths of a second. Cell boundaries stay hidden throughout the wave and as the start prompt fades in.

### Requirement: Safe-cell reveal animation
Newly opened safe cells and their clues SHALL quickly grow from the center of each tile to their final size. Multi-cell reveals SHALL stagger outward from the tapped cell, with a slower wave on the first successful reveal of a round. The animation SHALL honor Android's animation setting.

#### Scenario: Reveal cells on the first tap
- **WHEN** a player opens the first cell of a round
- **THEN** its revealed face grows into place immediately and nearby safe cells follow in a slower outward wave.

#### Scenario: Reveal cells with a matching chord
- **WHEN** a player opens neighbors by tapping a clue with a matching flag count
- **THEN** each newly opened cell grows into place as the faster wave reaches it, while gameplay actions remain available.

### Requirement: Frame the first opening
After the first successful reveal of an ongoing round, the camera SHALL wait for the reveal wave and then zoom as far as possible within its normal limits while keeping all newly opened cells clear of the header and mode selector. It SHALL center the tapped cell as closely as those bounds allow. A pan or pinch SHALL interrupt the camera move.

#### Scenario: Open an off-center block
- **WHEN** the first reveal opens a group whose edges would be clipped if the tapped cell were centered
- **THEN** the camera shifts just enough to keep the whole group visible at the largest scale that fits.

#### Scenario: Resume or keep playing
- **WHEN** the player resumes a round that already has opened cells or reveals more cells after the first opening
- **THEN** the first-opening framing does not replay, and subsequent reveals retain the current view until the player moves it or the round ends.

#### Scenario: Open the first cell with animations disabled
- **WHEN** the first reveal takes place with Android animations disabled
- **THEN** the opened cells appear and the camera frames them immediately.

### Requirement: Detonation screen motion
The first detonation that ends a round SHALL cause one brief lateral screen shake. A zoomed or panned board SHALL smoothly recenter and fit all cells during the mine reveal. With system animations disabled, the full board and available result controls SHALL appear immediately.

#### Scenario: Lose while zoomed or panned
- **WHEN** a direct tap or an incorrect chord detonates a mine on a zoomed or panned board
- **THEN** the view briefly shakes, then shows a centered full board before the next-round controls fade in. An enlarged board zooms out to the starting scale, while a smaller resting scale remains in use.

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

### Requirement: Board and gameplay colors
Settled unmarked covered cells SHALL read as a continuous accent field. Revealed safe cells SHALL use the active background and its text color for every clue. Flagged cells SHALL use a rounded inset highlight tinted from the active background and accent. The highlight SHALL match the shape and padding of the detonated mine's red highlight. A flagged cell SHALL show one flag glyph until its mine is revealed, then show one mine glyph within the same highlight. Ordinary revealed mines SHALL use a mine glyph on the accent field. Only the detonated mine SHALL use the red gameplay highlight. The start, play, and result controls SHALL use the active palette.

The board SHALL have subtly rounded outer corners. The outline of edge-connected revealed and marked cells SHALL round inside and outside turns within the board. Where an accent-colored region meets a revealed or marked cell along the board edge, the accent-colored side of the join SHALL curve inward.

#### Scenario: Compare a fresh board with a partially revealed board
- **WHEN** the player starts a round and then reveals several safe cells in either appearance
- **THEN** the unmarked covered area remains an accent field, and the revealed region uses the background and its text color.

#### Scenario: Inspect tile states after a loss
- **WHEN** the player loses after placing both correct and incorrect flags
- **THEN** a correctly flagged cell displays one mine glyph on a tinted highlight, an incorrectly flagged cell displays one flag glyph on the same style of highlight, and ordinary mines appear on the accent field. The detonated cell alone has a red highlight.

### Requirement: Resume the saved board view
Resume SHALL animate the unfinished board from a centered full-board view to its saved pan and zoom. The move SHALL use the same duration and easing as the first-reveal camera move. With Android animations disabled, Resume SHALL open at the saved view immediately.

#### Scenario: Return to a zoomed and panned board
- **WHEN** the player chooses Resume after returning to the start screen or reopening the app at the same screen size
- **THEN** the existing board comes into view, and the camera moves smoothly to the exact saved zoom and both saved pan coordinates. The original board entrance and cell reveals do not replay.

#### Scenario: Return to a zoomed-out or already centered board
- **WHEN** the saved zoom is below the usual starting zoom, or the saved view already matches the centered starting view
- **THEN** Resume starts centered at the smaller of the starting zoom and saved zoom and moves only as needed to reach the saved view.

#### Scenario: Resume in a different screen layout
- **WHEN** the player resumes after changing screen orientation or available screen size
- **THEN** the camera preserves the saved board location and relative zoom as closely as the new viewport bounds allow.

#### Scenario: Take over the camera during Resume
- **WHEN** the player begins a pan or pinch during the resume animation
- **THEN** the animation stops at its current position and the board follows the gesture without snapping to the old target.

#### Scenario: Resume with animations disabled
- **WHEN** the player resumes with Android animations disabled
- **THEN** the board opens at the restored view with its existing cells and controls immediately available.
