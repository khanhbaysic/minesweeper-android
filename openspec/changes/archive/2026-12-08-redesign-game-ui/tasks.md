## 1. Preferences and presentation

- [x] 1.1 Add persistent System, Light, and Dark appearance with Material 3 window styling. Preserve existing preferences, saved rounds, and records.
- [x] 1.2 Add saved English and Tiếng Việt language selection, localized strings and accessibility labels, and the Minesweeper launcher name.

## 2. Play screen and viewport

- [x] 2.1 Build the fixed icon-led header, reveal and flag controls, overflow, and supporting dialogs. Preserve new-round confirmation, results, help, and statistics.
- [x] 2.2 Fit the board on entry and on a new round. Implement two-axis panning, pinch and menu zoom, and fit reset while preserving cell input and viewport state across preference changes.

## 3. Verification

- [x] 3.1 Run strict OpenSpec validation, Gradle unit tests, debug assembly, and Android lint. Update the user guide for the new controls and preferences.
- [x] 3.2 On an Android emulator, verify fit at all difficulties, reach the last row and column, test tap and long-press against zoom and pan, and check language and theme changes during play. Capture a screenshot for the layout change.
