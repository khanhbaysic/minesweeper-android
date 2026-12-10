# Tasks

## 1. Palette and preferences

- [x] 1.1 Add Iris, Rose, Copper, Mint, Galaxy, and Seabed to the Material 3 palette catalog and preference resolver. Extend unit tests for the new accent/background pairs, text and clue contrast, marker colors, and translucent panels.
- [x] 1.2 Apply the resolved theme to the app window and Android system bars, and keep stored theme choices compatible. Verify Light and Dark upgrades, a new theme after restart, System following device appearance, and switching between presets with the same light or dark setting.

## 2. Theme bar and Settings

- [x] 2.1 Replace the overflow with a palette icon and animated two-color swatches with a thick selected ring. Verify every option is reachable on compact and wide layouts, accessible labels and state are exposed, and reduced motion skips the slide.
- [x] 2.2 Add the Settings gear below the start-screen actions and connect it to Language, Help, and Statistics. Verify these destinations in English and Vietnamese, that Settings is restricted to the start screen, and that the paused round resumes in the saved state.
- [x] 2.3 Move Zoom in, Zoom out, and Fit board to the board's accessibility actions, and update the help text. Verify gesture navigation and these actions, plus new-game confirmation and difficulty selection from their new entry points.

## 3. Integration

- [x] 3.1 Verify that changing themes on the start, play, win, and loss screens recolors the UI, keeps the board and camera stable, and leaves the timer and records correct. Inspect victory text over the Copper, Mint, Galaxy, and Seabed boards, then run the debug build, unit tests, lint, and strict OpenSpec validation.
- [x] 3.2 Verify intermediate background, accent, and text colors, interrupted transitions, and immediate updates when Android animations are disabled.
- [x] 3.3 Verify that swatches open downward on a phone-sized screen, scroll on a short screen, and leave the header and board in place. Check panel translucency where it overlaps the board.
- [x] 3.4 Compare frame times while switching themes on a fully visible Extreme board. Check that board colors, geometry, and cell interactions match the previous behavior.
- [x] 3.5 Verify that System and its swatch follow changes to the Material You palette and light or dark appearance, and that manual palettes retain their existing colors.
