# Design

## Context

`PalettePicker` currently renders `ThemeMode.entries` in a scrollable swatch column. `GameStore` persists the selected enum name under `theme_mode`. `MainActivity` reads it before composition to set the window background and system bar appearance, and `GameViewModel` uses it to initialize the game UI state. `MinesweeperTheme` owns the built-in and System palettes, derives foreground colors, and animates the active palette separately from board state.

## Goals / Non-Goals

**Goals**

- Resolve the catalog, selection, and first-frame palette consistently from one preference snapshot.
- Reuse the current theme roles and transitions so a custom palette reaches the same screens as a preset.
- Keep theme mutations independent of round, camera, timer, and record updates.

**Scope**

Theme Creator keeps a draft for the slot opened from the picker until the player saves it or closes Theme Creator.

## Decisions

### Store one theme catalog alongside game preferences

Keep `ThemeMode` as the built-in registry. Identify built-ins with the current enum names and give custom themes stable IDs in a distinct namespace. Each custom record stores two opaque sRGB colors and a stable display number. Label it with a localized format such as “Custom theme 1” so the swatch row can identify themes with similar colors and creation needs only two color controls.

Store a versioned theme snapshot in `GameStore` containing the selected ID, ordered visible IDs, hidden preset IDs, custom records, and next display number. Optional preset color and name overrides retain the original preset ID. Optional custom names preserve the numbered fallback for older slots. `GameViewModel` publishes the new catalog and selection together and saves them in one preferences edit per committed operation. System continues to resolve from the original device palette definitions. A saved edit keeps the current selection, while a newly created slot becomes active.

### Keep management anchored to the picker

Place the plus after the swatches in the same vertical scroll area. Interpolate the picker panel's measured bounds and rounded surface to the creator panel's safe-area bounds, and reverse the interpolation on close. Preserve the picker scroll position. Let the creator content scroll vertically when height is limited. Keep management gestures away from the board and restore keyboard focus to the plus using an outline focus indicator. Back closes the topmost surface and the Android animation setting governs the transition.

Keep the vertical picker keyed by stable theme IDs. Let a swipe scroll and a hold followed by a drag reorder. Animate neighboring swatches to their provisional positions and scroll near the top or bottom to reach offscreen positions. Commit the order on drop with one preference write. Cancellation restores the saved positions. Expose localized actions for keyboard and screen reader users.

Slide the icon menu out to the left as soon as the picker recognizes the long press. Keep the swatch's pointer gesture active while the finger is down, and dismiss the menu if the player starts dragging. Edit opens Theme Creator for that slot and preserves the current selection. Delete removes it and animates the remaining swatches into their new positions. Leave both actions disabled for System. The trailing plus opens a new draft. Keep only the palette editor in Theme Creator, with hue and saturation on a wheel, a brightness control, exact hex entry, and a paired preview. Use the visible catalog for duplicate checks in both the editor and the save operation.

### Derive custom roles from the two chosen colors

Use one custom palette resolver for the editor, picker, startup window, and animated app palette. Retain both chosen colors as opaque sRGB values, including matching colors. Start ordinary text from the black or white neutral that contrasts best against the background, tint it toward the selected accent using the existing palette style, and reduce the tint as needed to meet the text contrast target. Derive ink for accent-filled controls and mines against the accent itself. Check the immediate surfaces used for flags and translucent panels, deriving a surface-specific foreground where the normal ink falls short. Ensure the selection ring stands out on the picker surface.

Use the existing palette transition and window background callbacks. While editing the active theme, the color wheel and draft supply an in-memory target for the same 400 ms palette transition used for theme selection. An inactive theme can be edited and saved before switching to it from the picker. Back from the wheel restores the draft. Revert or closing the editor restores the saved palette. Persist colors on Save and preserve the built-in palette definitions and the device-driven System resolver.

## Risks / Trade-offs

- A full picker can place the plus beside a screen edge → Test safe-area positioning and scrolling with a compact window and large text.
- The column uses vertical gestures to browse and reorder → Test swipes, hold-and-release, dragging, edge scrolling, and interrupted drag separately.
- Deleting presets can leave stale selection or ordering references → Normalize loaded catalog data and require a visible selection, falling back to System when needed.
- A pop-up shown during play can accidentally forward an outside tap to the board → Verify dismissal and input interception with an active board underneath.

## Migration Plan

When the theme snapshot is absent, seed the original preset order and import a recognized `theme_mode` selection. Snapshots without overrides keep the original preset colors. Read the snapshot through the same normalization path at activity and ViewModel startup. Ignore malformed entries while retaining any usable catalog items, keep System available exactly once, and fall back to it when the selected entry is missing. The theme snapshot and legacy preference use their own keys so saved rounds, records, and language continue to load independently.
