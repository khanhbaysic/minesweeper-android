# Tasks

## 1. Saved theme selection

- [x] 1.1 Add LIGHT/DARK ThemeMode and GameStore read/write helpers for theme_mode. Verify absent, invalid, and incorrectly typed values fall back to light and a saved dark value reloads correctly.
- [x] 1.2 Expose themeMode and a selection action through GameUiState and GameViewModel. Verify initial state loads the preference, new rounds retain it, and selecting the current mode has no game effect.
- [x] 1.3 On an emulator with an existing saved round, select a theme and compare the board snapshot and records before and after. Verify the theme key is retained by later game saves and a corrupt board snapshot still permits loading the selected theme.

## 2. Appearance and chooser

- [x] 2.1 Add MinesweeperTheme and coordinated Material and board palettes under ui/theme/. Verify clue colors 1–8 meet the design's contrast target on their opened-cell background in both palettes.
- [x] 2.2 Replace fixed colors throughout MinesweeperApp with the corresponding theme roles. Inspect covered/open cells, flags, mines, explosions, incorrect flags, header, footer, menus, help, statistics, and result dialogs in each mode.
- [x] 2.3 Add the accessible header action and Vietnamese radio-choice dialog, wiring its event through MainActivity. Verify both selections, the selected-state announcement, dismissal, 48 dp touch target, and header layout at narrow widths and enlarged text.
- [x] 2.4 Update README.md with the theme selector and default behavior. Verify the documented action and both Vietnamese option labels match the working interface.

## 3. Window integration and round continuity

- [x] 3.1 Synchronize Android system bars with the selected theme in MainActivity. Verify icon legibility on the current emulator, inspect cold launch in saved dark mode, and check API 26 fallback navigation styling when that runtime is available.
- [x] 3.2 Exercise switching both directions during play with flags, a scrolled/zoomed board, and flag mode enabled. Verify board state, scroll, zoom, mode, and records are retained and elapsed time continues normally. Repeat while reviewing a finished round to verify its result and timer remain fixed.
- [x] 3.3 Verify dark preference retention through activity recreation, background/foreground, force-stop/relaunch, new rounds, difficulty changes, and a device light/dark setting change. Record the device/API and results in docs/KIEM_THU.md alongside light/dark screenshots.
- [x] 3.4 Run the Gradle wrapper tasks :app:testDebugUnitTest, :app:assembleDebug, and :app:lintDebug. Verify the existing engine suite and APK build pass, then install the APK and repeat theme selection through the normal launcher entry point.
