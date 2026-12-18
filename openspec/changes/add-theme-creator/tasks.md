# Tasks

## 1. Theme Catalog and Persistence

- [x] 1.1 Add stable IDs, catalog operations, and a versioned preference snapshot in `GameStore`. Add regression coverage for the legacy selection, initial order, restart round-trip, and malformed or missing entries.
- [x] 1.2 Wire create, select, delete, and move operations through `GameViewModel` so each operation saves a single consistent theme snapshot. Test selection by ID, a move across presets, inactive versus active deletion, and protection for System.

## 2. Palette Resolution and Startup

- [x] 2.1 Add custom palette generation and pair validation next to the existing palette helpers. Extend contrast tests with light, dark, near-threshold, and too-similar color pairs. Check clues, accent controls, flag tiles, the panel, and the selection ring against their actual surfaces.
- [x] 2.2 Use the same catalog resolver for `MainActivity` startup, the picker, and the animated app palette. Verify a selected custom palette appears from the first rendered screen after a cold start and that System can still use the Light and Dark palette definitions after those swatches are deleted.

## 3. Theme Creator and Management

- [x] 3.1 Add the plus button after the last swatch and animate it into an anchored pop-up containing every theme in a horizontally scrollable row. Verify safe-area placement, reachability with large text, modal input, focus return, Back and outside dismissal, and immediate opening with Android animations disabled.
- [x] 3.2 Add the two color selectors beside a live preview in the pop-up. Verify either selector updates the preview, valid colors appear in the saved and immediately applied swatch, invalid pairs show localized feedback, and dismissing a draft preserves committed theme changes.
- [x] 3.3 Add press-and-hold drag reordering to the swatch row with an insertion position, edge scrolling, and accessible move actions. Verify a swipe scrolls, a drop updates both theme views, an interrupted drag preserves the saved order, and System is movable.
- [x] 3.4 Add tap-to-mark deletion in the swatch row, a Delete button, and named confirmation. Verify tapping a swatch keeps the current appearance, Delete targets the marked theme only, System is protected, and the controls work with English and Vietnamese screen reader navigation.

## 4. Integration Checks

- [x] 4.1 On an emulator, create, reorder, and delete themes from the shared picker, then rotate, relaunch, and start a new round to verify persistence. Repeat during an enlarged and panned round and on a result screen to verify board state, flag mode, viewport, timer behavior, and records.
- [x] 4.2 Run `./gradlew.bat :app:testDebugUnitTest :app:lintDebug :app:assembleDebug` from the project root. If ADB can positively identify the owner's phone, install the debug APK on it explicitly with `adb install -r`. Check both active ADB servers if needed, and record device verification or availability.

MuMu Android 15 preserved the catalog across rotation, cold launch, and a new round. An enlarged, panned round kept its cells, flags, flag mode, camera, and records while the timer continued. A won round kept its result, elapsed time, and records after the active custom theme was deleted.

The compact pop-up passed large-text scrolling, Back and outside dismissal, focus return, and opening with Android animations disabled. Reordering passed touch drag, edge scrolling, cancellation, keyboard moves, and Android accessibility actions in English and Vietnamese.

All 52 JVM tests passed, Android Lint reported zero errors, and the debug APK built. ADB port 5037 listed two MuMu Android 15 emulators. The owner's physical phone connected on port 5038, and the APK installed successfully with `adb install -r`.

## 5. Theme Creator UI revisions

- [x] 5.1 Add a color wheel page for each selector with brightness and hex entry. Verify the color page, preview updates, and Back behavior.
- [x] 5.2 Move the surrounding swatches as a drag crosses their slots. Verify provisional movement, a saved drop, and cancellation.
- [x] 5.3 Morph the picker panel into Theme Creator and back. Verify compact layout, modal input, keyboard focus, and a clear plus background on touch dismissal.
- [x] 5.4 Edit preset and custom slots, add new slots from the trailing plus, and reject duplicate pairs. Verify saved edits across app restarts and run the Gradle checks.
- [x] 5.5 Allow similar or matching accent and background colors. Verify they save and reload while derived text remains readable.

MuMu Android 15 verified the color wheel, the selected plus outline, live movement before drop, keyboard focus return, modal dismissal over a covered tile, and use at 200% text size. Matching colors survived a cold launch. All 55 JVM tests passed, Android Lint reported zero errors, and the debug APK built. The physical phone was unavailable on both ADB servers for this revision.

## 6. Manage themes in the palette picker

- [x] 6.1 Open a new slot from the plus button and open an existing active slot from Edit. Keep reordering and deletion out of Theme Creator.
- [x] 6.2 Animate the icon-only Edit and Delete menu to the left of a swatch on hold and release. Delete from the menu and shift the remaining swatches into place.
- [x] 6.3 Drag swatches vertically in the picker with live neighbor motion and edge scrolling. Persist completed drops and discard canceled drags.

MuMu Android 15 verified the new-slot default, the side menu, editing in place, live reordering, drag cancellation, compact scrolling, and the System fallback after deleting the active theme. All 61 JVM tests passed, Android Lint reported zero errors, and the debug APK built. The physical phone was unavailable.

## 7. Preview edits and open swatch actions during a hold

- [x] 7.1 Open the swatch menu at the long-press threshold and hide it when the gesture becomes a drag. Verify both states before releasing the finger.
- [x] 7.2 Preview changes to existing themes across the app through the normal palette fade. Verify that Revert and closing without saving restore the saved colors and that Save persists the edit.

A separate MuMu Android 15 instance verified the hold and drag stages, intermediate color fade frames, Revert, wheel Back, saving, and closing a later unsaved edit. All 61 JVM tests passed, Android Lint reported zero errors, and the physical phone was unavailable.

- [x] 7.3 Keep the active selection when opening or saving another slot. Verify that the app previews edits only for the active theme and shows the saved colors after switching to an edited theme.

## 8. Editable slot names

- [x] 8.1 Add an editable name field with existing preset names and the singular New Theme default. Save name-only changes and retain names across app restarts.

Preset and custom renames passed restart checks. The final APK displayed New Theme in the dedicated Minesweeper test instance. All 63 JVM tests passed and Android Lint reported zero errors.
