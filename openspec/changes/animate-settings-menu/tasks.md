# Tasks

## 1. Gear and menu surface

- [x] 1.1 Add a Settings overlay in the start screen's Compose window with a measured gear anchor and a safe-area-constrained panel. Verify the gear keeps its position and both endpoints are placed correctly in portrait and landscape.
- [x] 1.2 Animate the surface bounds, corner shape, and scrim as the gear and menu replace each other. Verify the panel grows from the gear on open, contracts to it on Close, and snaps to each endpoint with Android animations disabled.

## 2. Submenu content and actions

- [x] 2.1 Move Language, How to Play, and Statistics into the shared panel. Fade between pages and animate the surface to fit each page. Verify all three submenu round trips and check that long content scrolls on a compact or large-font display while Close stays visible.
- [x] 2.2 Use the same parent navigation for Close, Android Back, and outside taps. Preserve immediate language selection and protect active input and focus while pages overlap. Verify rapid navigation, return to the gear, and a language switch with a paused round still available to resume.
- [x] 2.3 Apply an accent outline to Close on all four Settings pages. Verify the outline, accent headings, and normal body text in Light and a dark preset.

## 3. Integration

- [x] 3.1 Run `:app:testDebugUnitTest`, `:app:lintDebug`, and `:app:assembleDebug`. Install the APK on LDPlayer through ADB and verify the full gear → submenu → gear sequence, plus the independent new-round confirmation.
