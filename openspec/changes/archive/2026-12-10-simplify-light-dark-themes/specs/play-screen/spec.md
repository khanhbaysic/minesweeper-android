## ADDED Requirements

### Requirement: Board and gameplay colors
Settled unmarked covered cells SHALL read as a continuous accent field. Revealed safe cells SHALL use the active background and the original foreground for each clue value. Flags SHALL use the original yellow fill with a flag glyph and incorrect flags SHALL use their original colors and slashed glyph. Ordinary revealed mines SHALL use a mine glyph on the background. The start, play, and result controls SHALL use the active palette.

#### Scenario: Compare a fresh board with a partially revealed board
- **WHEN** the player starts a round and then reveals several safe cells in either appearance
- **THEN** the unmarked covered area remains an accent field, the revealed region takes on the background color, and each clue keeps its original foreground.

#### Scenario: Inspect tile states after a loss
- **WHEN** the player loses after placing both correct and incorrect flags
- **THEN** the plain covered area, flag glyph, slashed flag, ordinary mine, and red detonation are visually distinct.

## MODIFIED Requirements

### Requirement: New board entrance
Starting a new round SHALL expand the accent field from the bottom-left as a single seamless shape. Cell actions SHALL become available when the wave finishes. Resumed rounds SHALL keep the existing board visible. With Android animations disabled, a new board SHALL appear at its final size with cell actions available immediately.

#### Scenario: Start a new game
- **WHEN** the player selects New Game at any difficulty
- **THEN** a continuous wave covers the board from bottom-left to top-right in roughly eight tenths of a second. Cell boundaries stay hidden throughout the wave and as the start prompt fades in.

### Requirement: Result and board review
The result panels SHALL have translucent backgrounds and keep the finished board available for inspection. Close SHALL morph the win panel into the difficulty selector and New Game. A loss SHALL morph the reveal and flag selector directly into the replay panel after the mine reveal and zoom-out. The replay panel SHALL occupy reserved space.

#### Scenario: Celebrate a win
- **WHEN** the player wins the round
- **THEN** the camera settles on the full board. You Win! fades in over the board at screen center for one second. The reveal and flag selector then morphs into recent matches as the centered title fades out and moves to the top center of the panel.

#### Scenario: Close the win results
- **WHEN** a player wins and then selects Close under the recent matches
- **THEN** the matches panel changes size and position into the replay controls over about half a second, and New Game starts a fresh round at the selected difficulty.

#### Scenario: Inspect a loss
- **WHEN** a mine is opened and the loss reveal finishes
- **THEN** all mines are visible, the detonated mine uses its original red fill, incorrect flags are marked, and the reveal and flag selector morphs into the replay controls without shifting the board.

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

### Requirement: Radial mine reveal on loss
On a loss, the detonated mine SHALL appear immediately on a solid red tile without an inset outline. The other mine symbols SHALL appear outward at a steady speed scaled to the board, without a shockwave ring. The board SHALL lock reveal and flag input immediately. With system animations disabled, the final board SHALL appear immediately.

#### Scenario: Reveal mines outward from the impact
- **WHEN** a loss occurs with mines at different distances from the detonation
- **THEN** the red tile appears first, and other mines appear in groups based on their distance from the origin.

#### Scenario: Reach distant mines on a large board
- **WHEN** a loss on Hard or Extreme leaves mines at different distances near the far edge
- **THEN** the wave continues to reveal them in distance order through the farthest mine and reaches the farthest corner within 1.1 seconds at normal animation speed.

#### Scenario: Detonate a mine via a numbered clue
- **WHEN** opening neighbors from a clue detonates a mine
- **THEN** the red cell and the center of the reveal are the actual mine, and the player can see the origin on a zoomed board.

#### Scenario: Finish without animation
- **WHEN** the player loses with system animations disabled
- **THEN** the board shows the red detonation, all mines, and incorrect flags immediately, and the next-round controls are available.

### Requirement: Mine appearance animation
During a fresh loss, each mine symbol SHALL quickly grow from its center at the same speed as an opening safe cell. The detonated cell SHALL show its solid red fill immediately. The animation SHALL respect the system animation setting and leave the final mine symbols stationary.

#### Scenario: Watch the mine reveal
- **WHEN** a loss shows a detonated mine and other mines at different distances
- **THEN** the first symbol animates on the red tile, each following symbol animates as the wave reaches it, and nearer mines appear before farther mines.

#### Scenario: Review or skip the motion
- **WHEN** the player views a finished board after the animation or loses with system animations disabled
- **THEN** the mines render at their final size, and the player can use the next-round controls.

## REMOVED Requirements

### Requirement: Vibrant round screen palette
**Reason**: The board and theme coverage requirements define the active palette and the retained gameplay colors.
**Migration**: Existing rounds and appearance choices use the revised Light or Dark palette when rendered.
