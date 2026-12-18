# Theme Preferences Specification

## Purpose

Let players select and retain a comfortable light or dark appearance across the game while reading board states and continuing their current round.

## Requirements

### Requirement: Manual theme selection
A top-right palette button SHALL toggle a theme column that opens downward on the start, play, and result screens. Each swatch SHALL show an accent circle inside a background circle. A thick ring and accessible state SHALL mark the selection. The picker SHALL offer System, Light, Dark, Iris, Rose, Copper, Mint, Nebula, Seabed, and Wine. Theme selection SHALL ease the background, accent, and text colors together over 400 ms at the default Android animation speed.

#### Scenario: Switch to dark appearance
- **WHEN** the player selects Dark while using a light appearance
- **THEN** the still-open picker moves the selection ring to Dark immediately, and the screen colors ease into Dark.

#### Scenario: Switch to light appearance
- **WHEN** the player selects Light while using a dark appearance
- **THEN** the still-open picker moves the selection ring to Light immediately, and the screen colors ease into Light.

#### Scenario: Return to System
- **WHEN** the player selects System while a manual theme is active
- **THEN** the System swatch previews the device palette and receives the selection ring immediately. The game and window ease into the corresponding colors, and the system bar icons follow the displayed background.

#### Scenario: Select another theme during a transition
- **WHEN** the player taps a different theme before the previous color transition completes
- **THEN** the selection ring moves to the latest choice and the screen colors continue from their current values toward that theme.

#### Scenario: Dismiss the chooser
- **WHEN** the player toggles the palette button again or dismisses the picker with Android Back
- **THEN** the column slides upward and the current theme remains selected.

#### Scenario: Browse on a compact screen
- **WHEN** the screen is too short to show every swatch at once
- **THEN** the column scrolls vertically so every option remains reachable. The header remains visible and every swatch stays within the safe area.

#### Scenario: Open the picker over the board
- **WHEN** the palette column overlaps the board
- **THEN** the board is faintly visible through the panel, while the swatches retain their solid colors and selection ring.

#### Scenario: Use the chooser with accessibility settings
- **WHEN** a player uses a screen reader or disables Android animations
- **THEN** the palette button exposes its expanded state, each swatch announces its localized name and selection state, and the picker and theme changes respond immediately when animations are disabled.

### Requirement: Retained appearance preference
The app SHALL retain the selected theme across new rounds, difficulty changes, activity recreation, and app restarts. An absent or unrecognized preference SHALL select System. System SHALL follow device Material You colors and light or dark appearance on Android 12 and newer. Earlier versions SHALL use built-in Light or Dark for System. Manual themes SHALL retain their colors across device appearance changes and app upgrades.

#### Scenario: Open an existing installation
- **WHEN** the app launches on a device using dark appearance with a saved game and no theme preference
- **THEN** the first rendered play screen uses dark appearance and displays the saved round.

#### Scenario: Restart after choosing dark
- **WHEN** the player selects Dark and restarts the app on a device using light appearance
- **THEN** dark appearance is active on the first rendered play screen.

#### Scenario: Follow a device appearance change
- **WHEN** the player's appearance is set to System and the device changes appearance while the app is open
- **THEN** the play screen, System swatch, and system bars update to match the device.

#### Scenario: Use a new device color palette
- **WHEN** Android applies a different Material You palette on a supported device
- **THEN** the first swatch reflects the new device colors. If System is selected, the app also uses the new palette without replacing the round.

#### Scenario: Honor a manual override
- **WHEN** the device changes appearance while the player has selected a manual theme
- **THEN** the app continues using the selected theme.

#### Scenario: Upgrade with a manual selection
- **WHEN** the player upgrades from a version with a saved Light or Dark preference
- **THEN** the app retains that selection and its existing colors.

#### Scenario: Recover an unrecognized preference
- **WHEN** the app loads an unrecognized saved theme value
- **THEN** it follows the device appearance and restores any readable saved game and records.

#### Scenario: Restart after choosing a new theme
- **WHEN** a player selects Iris, Rose, Copper, Mint, Nebula, Seabed, or Wine and restarts the app
- **THEN** the start screen and the resumed or new round use the selected theme, and its swatch retains the selection ring.

### Requirement: Theme coverage and legibility
Themes SHALL cover app surfaces, controls, dialogs, board cells, and system bar icon contrast. Each theme SHALL define an accent, background, and readable ink. Light and Dark SHALL use blue accents with black and white base text respectively. Text on ordinary surfaces, including clues, SHALL blend the active accent into the base text color, with a stronger tint for dark text. Translucency, disabled states, and motion SHALL derive from the palette. Clues, flag tiles, and ordinary mines SHALL use the active palette. The detonated mine SHALL use a red highlight.

#### Scenario: Inspect a lost round in dark mode
- **WHEN** the player views a lost board in Dark or a new dark theme
- **THEN** ordinary mines are visible on the accent field, correctly flagged mines and incorrect flags use the same rounded inset highlight as placed flags, and the detonated mine uses red for its highlight.

#### Scenario: Use supporting screens in light mode
- **WHEN** the player uses the difficulty selector or opens Settings, Help, Statistics, or new-round confirmation in a light theme
- **THEN** the background, labels, actions, and selection indicators use the active palette and remain readable.

#### Scenario: Read the board and primary actions
- **WHEN** the player reads a revealed clue, the start prompt, or a primary action after the theme colors have settled
- **THEN** the text has at least 4.5:1 contrast against its immediate background, and the clue numbers use the active theme's text color.

#### Scenario: Follow the system appearance
- **WHEN** the player uses System and the device changes between light and dark
- **THEN** the app uses the corresponding light or dark device palette, with built-in Light or Dark as the fallback on Android versions before 12.

#### Scenario: Distinguish the new themes
- **WHEN** the player uses Iris, Rose, Copper, Mint, Nebula, Seabed, or Wine
- **THEN** the accent contrasts with the background by at least 4.5:1, and the active selection ring contrasts with the picker surface by at least 3:1.

### Requirement: Continue play while changing appearance
Changing appearance through the chooser or through a device change in System mode SHALL preserve the board layout, opened cells, flags, difficulty, zoom, pan position, flag mode, and records. The elapsed timer SHALL continue according to the foreground play-time rule. Selecting the current appearance preference SHALL have no additional game effect.

#### Scenario: Change theme during play
- **WHEN** the appearance changes with flags placed, an enlarged and panned board, and an active timer
- **THEN** the viewport, flag mode, and board state persist, attempts and wins stay the same, and the timer continues without resetting.

#### Scenario: Change theme after a win
- **WHEN** the appearance changes while the player reviews a won round
- **THEN** the round stays won and locked, its elapsed time stays fixed, and its win and best-time records are retained.
