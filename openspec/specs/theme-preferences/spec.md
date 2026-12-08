# Theme Preferences Specification

## Purpose

Let players select and retain a comfortable light or dark appearance across the game while reading board states and continuing their current round.

## Requirements

### Requirement: Manual theme selection
The three-dot menu SHALL open an appearance chooser with System, Light, and Dark options in the selected language. The chooser SHALL indicate the current selection and close after applying a chosen option immediately.

#### Scenario: Switch to dark appearance
- **WHEN** the player selects Dark while using light appearance
- **THEN** the chooser closes and the current game screen uses dark appearance.

#### Scenario: Switch to light appearance
- **WHEN** the player selects Light while using dark appearance
- **THEN** the chooser closes and the current game screen uses light appearance.

#### Scenario: Return to System
- **WHEN** the player selects System while a manual theme is active
- **THEN** the chooser closes and the game and Android system bars immediately match the device's current light or dark setting.

#### Scenario: Dismiss the chooser
- **WHEN** the player dismisses the chooser without selecting an option
- **THEN** the current theme remains selected.

### Requirement: Retained appearance preference
The app SHALL retain System, Light, or Dark across new rounds, difficulty changes, activity recreation, and app restarts. An absent or unrecognized preference SHALL select System. System SHALL follow the device's current light or dark setting, including changes while the app is open. Saved Light and Dark choices SHALL remain active as the device appearance changes and across an app upgrade.

#### Scenario: Open an existing installation
- **WHEN** the app launches on a device using dark appearance with a saved game and no theme preference
- **THEN** the first rendered play screen uses dark appearance and displays the saved round.

#### Scenario: Restart after choosing dark
- **WHEN** the player selects Dark and restarts the app on a device using light appearance
- **THEN** dark appearance is active on the first rendered play screen.

#### Scenario: Follow a device appearance change
- **WHEN** the player's appearance is set to System and the device changes appearance while the app is open
- **THEN** the play screen and system bar appearance update to match the device.

#### Scenario: Honor a manual override
- **WHEN** the device changes appearance while the player has selected Light or Dark
- **THEN** the app continues using the selected appearance.

#### Scenario: Upgrade with a manual selection
- **WHEN** the player upgrades from a version with a saved Light or Dark preference
- **THEN** the app retains that selection.

#### Scenario: Recover an unrecognized preference
- **WHEN** the app loads an unrecognized saved theme value
- **THEN** it follows the device appearance and restores any readable saved game and records.

### Requirement: Theme coverage and legibility
Each theme SHALL cover screen surfaces, text, controls, menus, dialogs, board cells, and system bar icon contrast. Covered, revealed, flagged, exploded, and incorrectly flagged cells SHALL remain distinguishable. Revealed clues 1 through 8 SHALL remain readable against their cell background.

#### Scenario: Inspect a lost round in dark mode
- **WHEN** the player views a lost board using dark appearance
- **THEN** visible mines, the explosion, incorrect flags, safe clues, and the next-round controls can be distinguished.

#### Scenario: Use supporting screens in light mode
- **WHEN** the player opens the difficulty menu, help, statistics, or new-round confirmation in light appearance
- **THEN** their backgrounds, text, and controls use readable colors consistent with that appearance.

### Requirement: Continue play while changing appearance
Changing appearance through the chooser or through a device change in System mode SHALL preserve the board layout, opened cells, flags, difficulty, zoom, pan position, flag mode, and records. The elapsed timer SHALL continue according to the foreground play-time rule. Selecting the current appearance preference SHALL have no additional game effect.

#### Scenario: Change theme during play
- **WHEN** the appearance changes with flags placed, an enlarged and panned board, and an active timer
- **THEN** the viewport, flag mode, and board state persist, attempts and wins stay the same, and the timer continues without resetting.

#### Scenario: Change theme after a win
- **WHEN** the appearance changes while the player reviews a won round
- **THEN** the round stays won and locked, its elapsed time stays fixed, and its win and best-time records are retained.
