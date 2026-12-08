# Proposal

## Why

Minesweeper currently opens straight to a board and uses a generic dialog for either outcome. A start screen gives players a place to choose their difficulty, and distinct win and loss screens make the outcome and next action clear.

## What Changes

- Open to a start screen with the Minesweeper app icon, a left and right difficulty selector, and a New Game button. Give players a way to resume an unfinished round.
- Add a top-left arrow from gameplay and either result back to the start screen.
- Slide difficulty names horizontally as the player steps through Easy, Medium, and Hard.
- Show recent match results on a win, with a Close button under the list. Closing the results shows the difficulty selector and New Game controls beside the finished board.
- On a loss, immediately turn the detonated cell red, reveal other mines in an expanding circular wave, and show the difficulty selector and New Game controls for the next round.
- Use a vivid cobalt accent across the round screens in light and dark appearances.

## Capabilities

### New Capabilities

### Modified Capabilities

- `play-screen` covers the start screen, difficulty selection, navigation, round outcomes, and visual feedback.
- `session-and-records` covers pausing and resuming through the start screen and storing recent completed matches.

## Impact

The change affects the Compose navigation and board presentation, localized resources, Material 3 palette, timer lifecycle, and local storage. Archive `redesign-game-ui` before this change so the shared play-screen requirements merge in implementation order.
