# Theme Preferences Delta

## Purpose

Let players select and retain a comfortable light or dark appearance across the game while reading board states and continuing their current round.

## ADDED Requirements

### Requirement: Manual theme selection
The screen SHALL expose a header action labelled “Đổi giao diện” to accessibility services. It SHALL open a “Giao diện” chooser with “Sáng” and “Tối” options, identify the selected option, and apply a chosen option immediately before closing the chooser.

#### Scenario: Switch to dark appearance
- **WHEN** the player selects “Tối” from the chooser while using light appearance
- **THEN** the chooser closes and the current game screen uses dark appearance.

#### Scenario: Switch back or dismiss
- **WHEN** the player selects “Sáng” while using dark appearance
- **THEN** the screen immediately uses light appearance.

#### Scenario: Dismiss the chooser
- **WHEN** the player dismisses the chooser without selecting an option
- **THEN** the current theme remains selected.

### Requirement: Retained appearance preference
The app SHALL retain the selected theme across new rounds, difficulty changes, activity recreation, and app restarts. It SHALL start in light mode when the preference is absent or unrecognized. Device appearance changes SHALL preserve the player's manual selection.

#### Scenario: Open an existing installation
- **WHEN** the app launches with a saved game and no theme preference
- **THEN** it opens the saved game in light mode.

#### Scenario: Restart after choosing dark
- **WHEN** the player selects “Tối” and restarts the app
- **THEN** dark appearance is active on the first rendered game screen.

#### Scenario: Change device appearance
- **WHEN** the device switches to light appearance after the player selected “Tối”
- **THEN** the game continues to use dark appearance.

#### Scenario: Recover an unrecognized preference
- **WHEN** the app loads an unrecognized saved theme value
- **THEN** it selects light appearance and restores any readable saved game and records.

### Requirement: Theme coverage and legibility
Each theme SHALL cover screen surfaces, text, controls, menus, dialogs, board cells, and system bar icon contrast. Covered, revealed, flagged, exploded, and incorrectly flagged cells SHALL remain distinguishable. Revealed clues 1 through 8 SHALL remain readable against their cell background.

#### Scenario: Inspect a lost round in dark mode
- **WHEN** the player views a lost board using dark appearance
- **THEN** visible mines, the explosion, incorrect flags, safe clues, and the result dialog can be distinguished.

#### Scenario: Use supporting screens in light mode
- **WHEN** the player opens the difficulty menu, help, statistics, or new-round confirmation in light appearance
- **THEN** their backgrounds, text, and controls use readable colors consistent with that appearance.

### Requirement: Continue play while changing appearance
Changing theme SHALL preserve the board layout, opened cells, flags, difficulty, zoom, scroll position, flag mode, and records. The elapsed timer SHALL continue normally according to the foreground play-time rule. Selecting the current theme SHALL have no additional game effect.

#### Scenario: Change theme during play
- **WHEN** the player changes appearance with flags placed, an enlarged and scrolled board, and an active timer
- **THEN** those play settings and board state persist, attempts and wins are unchanged, and the timer continues without resetting.

#### Scenario: Change theme after a win
- **WHEN** the player changes appearance while reviewing a won round
- **THEN** the round stays won and locked, its elapsed time stays fixed, and its win and best-time records are retained.
