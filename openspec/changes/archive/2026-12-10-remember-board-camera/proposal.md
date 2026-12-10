# Proposal

## Why

Players can lose their place in a large board after closing the app. Returning from the start screen also lacks the smooth camera motion used after the first reveal.

## What Changes

- Save the horizontal and vertical camera position and exact zoom level with the unfinished round when the player goes back to the start screen or leaves the app.
- When the player chooses Resume, start with the full board in view and animate to the saved position and zoom at the same speed as the first-reveal camera move.
- Respect Android's animation setting and keep existing saved rounds playable when they lack camera data.
- Start each new round centered at the usual starting zoom.

## Capabilities

### Modified Capabilities

- `play-screen` defines the camera motion on Resume and its relationship to first-reveal zoom.
- `session-and-records` defines how the unfinished round's viewport is saved and restored.

## Impact

The camera controller, play-screen navigation, and local session storage are affected. The existing board state and timer are restored alongside the camera.
