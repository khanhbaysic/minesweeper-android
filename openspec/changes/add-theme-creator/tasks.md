# Tasks

## 1. Theme Catalog and Persistence

- [ ] 1.1 Add stable IDs, catalog operations, and a versioned preference snapshot in `GameStore`. Add regression coverage for the legacy selection, initial order, restart round-trip, and malformed or missing entries.
- [ ] 1.2 Wire create, select, delete, and move operations through `GameViewModel` so each operation saves a single consistent theme snapshot. Test selection by ID, a move across presets, inactive versus active deletion, and protection for System.

## 2. Palette Resolution and Startup

- [ ] 2.1 Add custom palette generation and pair validation next to the existing palette helpers. Extend contrast tests with light, dark, near-threshold, and too-similar color pairs. Check clues, accent controls, flag tiles, the panel, and the selection ring against their actual surfaces.
- [ ] 2.2 Use the same catalog resolver for `MainActivity` startup, the picker, and the animated app palette. Verify a selected custom palette appears from the first rendered screen after a cold start and that System can still use the Light and Dark palette definitions after those swatches are deleted.

## 3. Theme Creator and Management

- [ ] 3.1 Add the plus button after the last swatch and animate it into an anchored pop-up containing every theme in a horizontally scrollable row. Verify safe-area placement, reachability with large text, modal input, focus return, Back and outside dismissal, and immediate opening with Android animations disabled.
- [ ] 3.2 Add the two color selectors beside a live preview in the pop-up. Verify either selector updates the preview, valid colors appear in the saved and immediately applied swatch, invalid pairs show localized feedback, and dismissing a draft preserves committed theme changes.
- [ ] 3.3 Add press-and-hold drag reordering to the swatch row with an insertion position, edge scrolling, and accessible move actions. Verify a swipe scrolls, a drop updates both theme views, an interrupted drag preserves the saved order, and System is movable.
- [ ] 3.4 Add tap-to-mark deletion in the swatch row, a Delete button, and named confirmation. Verify tapping a swatch keeps the current appearance, Delete targets the marked theme only, System is protected, and the controls work with English and Vietnamese screen reader navigation.

## 4. Integration Checks

- [ ] 4.1 On an emulator, create, reorder, and delete themes from the shared picker, then rotate, relaunch, and start a new round to verify persistence. Repeat during an enlarged and panned round and on a result screen to verify board state, flag mode, viewport, timer behavior, and records.
- [ ] 4.2 Run `./gradlew.bat :app:testDebugUnitTest :app:lintDebug :app:assembleDebug` from the project root. If ADB can positively identify the owner's phone, install the debug APK on it explicitly with `adb install -r`. Check both active ADB servers if needed, and record device verification or availability.
