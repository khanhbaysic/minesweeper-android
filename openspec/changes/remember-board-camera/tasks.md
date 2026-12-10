# Tasks

## 1. Capture and save the camera

- [x] 1.1 Define the zoom and board-position snapshot and its conversion to viewport coordinates. Extend the geometry tests to cover an exact round trip, changed layout bounds, and a position beyond a board edge.
- [x] 1.2 Add optional camera data to local session storage. Verify that camera data round-trips and that missing or malformed camera data leaves the saved board, timer, and records readable.
- [x] 1.3 Connect settled camera checkpoints and capture the viewport on Back and activity stop. Verify that a camera-only move is saved and that a new round starts clear of the previous camera.

## 2. Restore the view on Resume

- [x] 2.1 Restore after measuring the play screen, using the same 450 ms tween and easing as first-reveal framing. Verify that a zoomed and panned round settles at its stored view, and that a saved zoom below the starting scale is respected.
- [x] 2.2 Cancel the resume move on manual camera input, preserve the saved target if the player leaves during the move, and support disabled Android animations. Verify each behavior in the emulator.

## 3. Verify the full flow

- [x] 3.1 On a large board, compare camera position, zoom, cells, and elapsed time before leaving and after Resume through both Back and a cold process restart. Check first-reveal framing and a fresh New Game, then run the debug build, unit tests, lint, and strict OpenSpec validation.
