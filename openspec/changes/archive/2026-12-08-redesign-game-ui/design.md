# Design

## Context

The Compose screen owns the board layout and exposes cell actions through the ViewModel. The game engine is plain Kotlin, and the store saves enum names, a board snapshot, and records. The current board uses horizontal scrolling inside a vertically scrolling play screen.

## Goals and scope

Allocate the safe-area space between a fixed header and mode control to the board. Keep the full board visible on entry and maintain precise cell input as the viewport changes. Apply appearance and language separately from game state and leave the engine and data format compatible with existing games.

## Decisions

- Use the app's Material 3 and board color roles with flat tiles, a compact header, and a two-option icon control. Use the overflow for secondary actions and keep its rows labelled. Include a DayNight XML theme for the window's initial system appearance.
- Measure both viewport dimensions, fit square cells, and transform one clipped board layer. Clamp horizontal and vertical positions independently. Anchor pinch zoom at the fingers and menu zoom at the viewport center. A new round resets the viewport and input mode, including a same-difficulty replay.
- Consume drag and multi-touch events before cell interactions can interpret them as taps or long presses. Keep ordinary cell actions and their screen reader semantics. Use brief, non-bouncing Compose motion for menu zoom and fit. Finger-driven gestures update the transform directly.
- Keep System as the fallback appearance and resolve it against the device configuration. Preserve saved Light and Dark values. Use separate English and Vietnamese Android string resources inside a live, explicitly localized Compose context. Keep language and theme preferences independent from saved rounds and records.

## Risks and mitigations

- Cells are small in the fitted view on narrow screens. Scale graphics to the cell, keep the menu controls at standard Android touch sizes, and make zoom available from both pinch and the menu.
- A system configuration change can recreate the activity. Keep the gameplay state in the ViewModel and save the viewport independently so the existing round can continue.
- The existing theme specification lives in an unarchived change. Merge `add-light-dark-themes` into the main specs before archiving this redesign.
