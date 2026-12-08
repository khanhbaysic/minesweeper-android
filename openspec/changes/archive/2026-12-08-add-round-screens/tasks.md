# Tasks

## 1. Round lifecycle and persistence

- [x] 1.1 Add Home and Board navigation actions and gate the timer on both the foreground and the open round. Verify Back pauses timing, Resume preserves the active board and viewport, and a process relaunch offers Resume for a saved round with progress.
- [x] 1.2 Persist the latest five completed matches per difficulty atomically with the board and aggregate records. Test the history cap, duplicate prevention, abandoned rounds, and loading existing saves with missing or corrupt history.

## 2. Round screens and presentation

- [x] 2.1 Add the Home screen, shared Back action, and localized difficulty selector with directional slide transitions. Verify the disabled endpoints, fast repeated navigation, disabled animations, and the new-round confirmation when replacing a paused match.
- [x] 2.2 Add the win history panel and shared next-round controls. Verify that a win shows the current result first with Close below the list, Close shows the selector with the completed difficulty selected, and the list and controls fit on short screens.
- [x] 2.3 Animate the loss reveal from the actual detonated mine. Test the distance ordering, ties, and a clue-triggered loss. Verify the red origin, zoomed origin visibility, locked board, incorrect flags, disabled motion, and immediate Back behavior.
- [x] 2.4 Update the cobalt appearance tokens, app icon accents, and launch window colors. Verify clue and control contrast in Light and Dark, and verify the new screens follow System appearance. Update the user guide with the start, resume, and result flows.

## 3. Integration checks

- [x] 3.1 Run strict OpenSpec validation and the Gradle unit test, debug build, and lint tasks. On an emulator, exercise launch, win, loss, Back, Resume, and starting a new fitted board. Check English and Tiếng Việt, then capture the start, win, and loss screens.
