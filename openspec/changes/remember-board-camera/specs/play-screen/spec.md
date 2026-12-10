# Spec Delta

## ADDED Requirements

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

## MODIFIED Requirements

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
