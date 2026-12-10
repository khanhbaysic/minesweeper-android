# Design

## Context

`MinesweeperPalette` supplies the Material 3 color scheme and board colors. `ThemeMode` saves a stable appearance preference and is also used to set Android system bar icon contrast. The current header menu bundles appearance, settings, round setup, and discrete camera actions.

## Goals / Non-Goals

- Make theme previews quick to compare on the start screen, during play, and after a result.
- Keep the palette small, with three base colors per theme and the established colors for gameplay markers.
- Keep header geometry stable while browsing themes so a palette change preserves the board and camera.

## Decisions

### Theme catalog

Use the catalog below as the source for swatches, Material colors, board colors, and Android window appearance. Iris uses Iris 9 and 2, Rose uses Pink 11 and 2, Copper uses dark Orange 9 and 1, and Mint uses dark Mint 9 and 1. Galaxy and Seabed use custom electric pink and neon green accents over Radix dark Violet 3 and dark Blue 3, respectively. [Radix light definitions](https://raw.githubusercontent.com/radix-ui/colors/main/src/light.ts) · [Radix dark definitions](https://raw.githubusercontent.com/radix-ui/colors/main/src/dark.ts)

| Theme | Accent | Background | Default text | Accent ink | Accent/background | Text/background | Ink/accent |
| --- | --- | --- | --- | --- | ---: | ---: | ---: |
| Light | `#7EA9BE` | `#F6F6F4` | `#000000` | `#000000` | 2.34:1 | 19.41:1 | 8.31:1 |
| Dark | `#3D9CBD` | `#101720` | `#FFFFFF` | `#101720` | 5.74:1 | 18.02:1 | 5.74:1 |
| Iris | `#5B5BD6` | `#F8F8FF` | `#111111` | `#F8F8FF` | 5.08:1 | 17.86:1 | 5.08:1 |
| Rose | `#C2298A` | `#FEF7FB` | `#111111` | `#FEF7FB` | 5.01:1 | 17.90:1 | 5.01:1 |
| Copper | `#F76B15` | `#17120E` | `#F7F7F7` | `#17120E` | 6.26:1 | 17.36:1 | 6.26:1 |
| Mint | `#86EAD4` | `#0E1515` | `#F7F7F7` | `#0E1515` | 12.96:1 | 17.24:1 | 12.96:1 |
| Galaxy | `#FF4FD8` | `#291F43` | `#F7F7F7` | `#291F43` | 5.37:1 | 14.29:1 | 5.37:1 |
| Seabed | `#7DFF3A` | `#0D2847` | `#F7F7F7` | `#0D2847` | 11.50:1 | 13.89:1 | 11.50:1 |

Calculate contrast with the WCAG sRGB relative-luminance formula. Use 4.5:1 for regular text and the new accent/background pairs, and at least 3:1 for the selection ring against its surrounding surface. Light keeps its original 2.34:1 accent/background pairing as requested. The minimum legacy clue contrast against the six new backgrounds ranges from 6.40:1 to 10.28:1 using the corresponding light or dark board marks. [W3C text contrast guidance](https://www.w3.org/WAI/WCAG21/Understanding/contrast-minimum.html) · [W3C non-text contrast guidance](https://www.w3.org/WAI/WCAG22/Understanding/non-text-contrast.html)

Use the background as the contrasting ink for the new accent fills. Derive surfaces and translucency from the same three colors. Reuse the light or dark clue, flag, and detonation colors in the new palettes. On Copper, Mint, Galaxy, and Seabed, give the centered victory text a thin contrasting outline in the palette's background color when it crosses the accent field. Keep the prompt and victory text unboxed.

On Android 12 and later, derive System's accent, background, and inks from the device's current Material You `primary`, `surface`, `onSurface`, and `onPrimary` colors for its light or dark appearance. Read them again when Android changes the activity configuration. Use the built-in Light or Dark palette before Android 12. Keep the established gameplay marks and use the same resolved System palette for both the swatch and the transition target. [Android Dynamic Color](https://developer.android.com/develop/ui/compose/designsystems/material3#dynamic_color_schemes)

### Palette picker

Keep a small palette icon anchored at the top-right. A rounded column of swatches opens downward beneath it in roughly 240 ms. Keep the header, including the Back arrow, mine count, and timer, visible. Let the column scroll vertically when it reaches the bottom safe area and bring the active swatch into view when it opens.

Each swatch uses a smaller solid accent circle inside a larger background circle. Draw a separated 3 dp selection ring using ink that contrasts with the column. Show the device's resolved colors on the System swatch and distinguish it with a small device glyph. Give each icon and swatch a touch target of at least 48 dp, a localized name, and the selected or expanded semantics appropriate to the control. [Android Compose accessibility defaults](https://developer.android.com/develop/ui/compose/accessibility/api-defaults)

Apply taps live and keep the column open for comparison. Close it through the palette toggle or Android Back. Open and close immediately when Android animations are disabled. Use the shared translucent panel background and solid swatch colors. Overlay the column on the play area so it leaves header measurements and board fit padding stable throughout the slide.

On a theme tap, move the selection ring immediately and ease the accent, background, and inks to their new values together over 400 ms. Use the same animated colors for Material roles, board fills, and the window background. Choose system bar icon contrast and the existing light or dark board marks against the displayed background. A second tap retargets the transition from its current colors. Disabled Android animations apply the selection immediately. On startup, render the saved theme from the first frame.

Keep changing Material color schemes around the controls and dialogs. The board reads animated colors during drawing, so palette frames can reuse the tile layout, text measurements, and input state. Idle covered tiles share the board's accent fill.

### Start-screen Settings and camera controls

Place a Settings gear beneath the New Game and Resume action group. Open a Settings dialog using the existing style and reuse the language, help, and statistics panels. The start and replay selectors remain the entry points for difficulty and starting a new round. Update help and accessibility labels in English and Vietnamese.

Keep pinch and pan on the board and expose its existing discrete Zoom in, Zoom out, and Fit board operations as localized Android accessibility actions. Use the current camera availability rules for ready boards and result transitions.

## Risks / Trade-offs

- The picker temporarily covers a narrow area along the right side of the board. It leaves the board camera and game controls in place when opened or closed.
- Some new presets share the same dark or light bar style. Update the window background when the resolved preset changes, including between two dark or two light palettes.
- A theme label or animation could reset an in-progress view if it keys board state. Keep the round, camera, input mode, and saved view independent of theme selection.

## Migration Plan

Retain the existing System, Light, and Dark preference values. Add stable values for the six presets and keep System as the fallback for an unrecognized value. This change builds on the active `simplify-light-dark-themes` delta. Merge that delta first when archiving so the expanded theme coverage is applied last.
