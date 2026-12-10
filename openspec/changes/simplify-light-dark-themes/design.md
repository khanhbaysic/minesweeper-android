## Visual direction

The reference boards read as a single blue field, with openings that use the surrounding background. Apply that treatment to the existing Minesweeper layout and mechanics.

| Appearance | Accent | Background | Default text |
| --- | --- | --- | --- |
| Light | `#7EA9BE` soft blue | `#F6F6F4` off-white | `#000000` |
| Dark | `#3D9CBD` brighter blue | `#101720` ink | `#FFFFFF` |

Use black for text on the Light accent. Use Dark's ink background color for small text and symbols on its brighter accent. Use the default foreground on background surfaces and retain the existing board colors for each clue number, flags, incorrect flags, and the detonated mine.

## Board and controls

- Use an uninterrupted accent field for settled unmarked covered cells. Exposed cells use the background and their original clue colors. Apply restrained foreground outlines where individual cell boundaries help identify a target.
- During the entrance wave the accent field expands from the bottom-left corner as a single shape. The empty board stays seamless as the start prompt fades in.
- Use the original yellow fill and dark glyph for flagged cells. Show an ordinary revealed mine on the background. Mark the detonated mine with its original red fill and white glyph. Use the original incorrect-flag colors and slash. Preserve the radial order, shake, haptic, and camera behavior.
- Keep the empty-board prompt and victory announcement as text over the board. Choose a legible palette foreground for each. Keep the existing result transitions.
- Use the accent for primary buttons, the selected mode, and the newest result. Use forms, outlines, and text to show focus, selection, and disabled states. Use the background at partial opacity for the translucent result surfaces and header. Compositing and anti-aliasing may blend the three colors.
- Preserve the in-app mine silhouette and round center detail and render them against theme colors. The Android launcher retains its existing fixed artwork. Match the app-owned launch window and system bar appearance to the active theme.

## Implementation and verification

Use one palette definition per appearance and explicitly map the Material 3 and board roles used by the app. Check component defaults for inherited colors, including dialog scrims, ripples, tonal elevation, disabled controls, and outlines. The chooser retains System, Light, and Dark, and System selects the corresponding appearance from the device.

Extend the existing contrast tests to cover clue and accent pairings in both themes and check the composited panel colors. Inspect start, play, menus, victory, and loss in both themes, including a zoomed board and an in-progress appearance switch.
