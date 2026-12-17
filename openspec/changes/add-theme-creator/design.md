# Design

## Context

`PalettePicker` currently renders `ThemeMode.entries` in a scrollable swatch column. `GameStore` persists the selected enum name under `theme_mode`. `MainActivity` reads it before composition to set the window background and system bar appearance, and `GameViewModel` uses it to initialize the game UI state. `MinesweeperTheme` owns the built-in and System palettes, derives foreground colors, and animates the active palette separately from board state.

## Goals / Non-Goals

**Goals**

- Resolve the catalog, selection, and first-frame palette consistently from one preference snapshot.
- Reuse the current theme roles and transitions so a custom palette reaches the same screens as a preset.
- Keep theme mutations independent of round, camera, timer, and record updates.

**Scope**

The pop-up keeps a new palette draft alongside controls for the theme catalog saved on the device.

## Decisions

### Store one theme catalog alongside game preferences

Keep `ThemeMode` as the built-in registry. Identify built-ins with the current enum names and give custom themes stable IDs in a distinct namespace. Each custom record stores two opaque sRGB colors and a stable display number. Label it with a localized format such as “Custom theme 1” so the swatch row can identify themes with similar colors and creation needs only two color controls.

Store a versioned theme snapshot in `GameStore` containing the selected ID, ordered visible IDs, hidden preset IDs, custom records, and next display number. `GameViewModel` publishes the new catalog and selection together and saves them in one preferences edit per committed operation. Keeping these values together avoids restoring a selected ID that has just been deleted. Recording hidden built-in IDs lets their definitions continue to support System and makes it possible to add future presets without resurfacing deleted ones.

### Keep management anchored to the picker

Place the plus after the swatches in the same vertical scroll area. Expand a focusable Material 3 pop-up surface from that button and bound it within the safe area, allowing it to open upward near the bottom. Let the pop-up contents scroll vertically if height is limited. Keep the picker open behind the pop-up and route Back to the topmost surface first. Consume management gestures before they reach the board, restore focus to the plus on dismissal, and honor the Android animation setting.

Render a horizontally scrollable swatch row keyed by stable theme IDs. Let a swipe scroll and a press-and-hold initiate drag. Show a provisional insertion position during drag and scroll near the row edges to reach offscreen positions. Commit the order to the shared catalog at drop so the main picker updates immediately with one preference write. Cancellation discards the provisional order. Expose localized move-earlier and move-later actions for keyboard and screen reader users.

Place the separate accent and background selectors together beside a live preview in the same pop-up. A swatch tap sets the pending deletion target and identifies it separately from the active theme. Enable Delete for a deletable target and use a named confirmation before writing the change. A drag operates on the swatch order independently of the pending deletion target and color draft.

### Derive custom roles from the two chosen colors

Use one custom palette resolver for the editor, picker, startup window, and animated app palette. Retain the chosen accent and background as opaque sRGB values. Check their contrast at save time so covered and revealed regions remain distinguishable. Start ordinary text from the black or white neutral that contrasts best against the background, tint it toward the selected accent using the existing palette style, and reduce the tint as needed to meet the text contrast target. Derive ink for accent-filled controls and mines against the accent itself. Check the immediate surfaces used for flags and translucent panels, deriving a surface-specific foreground where the normal ink falls short. Ensure the selection ring stands out on the picker surface.

Use the existing palette transition and window background callbacks. Keep the color draft local to the pop-up until Save and preserve the existing built-in palette definitions and the device-driven System resolver.

## Risks / Trade-offs

- Similar accent and background colors can hide the boundary between covered and revealed cells → Show localized feedback beside the color controls and disable Save below the documented contrast threshold.
- A full picker can place the plus beside a screen edge → Test safe-area positioning and scrolling with a compact window and large text.
- The row uses horizontal gestures to browse and reorder → Test ordinary swipes, long-press dragging, edge scrolling, and interrupted drag separately.
- Deleting presets can leave stale selection or ordering references → Normalize loaded catalog data and require a visible selection, falling back to System when needed.
- A pop-up shown during play can accidentally forward an outside tap to the board → Verify dismissal and input interception with an active board underneath.

## Migration Plan

When the theme snapshot is absent, seed the original preset order and import a recognized `theme_mode` selection. Read the snapshot through the same normalization path at activity and ViewModel startup. Ignore malformed entries while retaining any usable catalog items, keep System available exactly once, and fall back to it when the selected entry is missing. The theme snapshot and legacy preference use their own keys so saved rounds, records, and language continue to load independently.
