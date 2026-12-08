# Language Preferences Specification

## Purpose

Let players use the entire game in English or Vietnamese and retain their choice between sessions.

## Requirements

### Requirement: Default language and language chooser
The app SHALL use English when the saved language is absent or unrecognized, independent of the device language. The three-dot menu SHALL open a language chooser with English and Tiếng Việt options, indicate the current selection, and apply the selected language immediately.

#### Scenario: Open on a Vietnamese device
- **WHEN** a device set to Vietnamese opens the app without a saved language
- **THEN** the play screen and menu use English and the language chooser indicates English.

#### Scenario: Switch the interface to Vietnamese
- **WHEN** the player selects Tiếng Việt in the language chooser
- **THEN** the menu, difficulty names, round and result information, help, statistics, control labels, and accessibility descriptions use Vietnamese.

#### Scenario: Return to English
- **WHEN** the player opens the language chooser in Vietnamese and selects English
- **THEN** the same interface uses English.

#### Scenario: Dismiss the chooser
- **WHEN** the player dismisses the language chooser without making a selection
- **THEN** the current language remains active.

### Requirement: Retained language and round continuity
The app SHALL retain the selected language across rounds, activity recreation, and app restarts. A language change SHALL preserve the board, difficulty, flags, flag mode, viewport, round status, elapsed time, and records.

#### Scenario: Switch languages on an enlarged board
- **WHEN** a player changes the language during a live round with flags placed and the viewport zoomed and panned
- **THEN** play continues from the same board and view with the same flag mode and records, and the foreground timer continues normally.

#### Scenario: Relaunch after choosing Vietnamese
- **WHEN** the player selects Tiếng Việt and relaunches the app
- **THEN** the first play screen uses Vietnamese and any readable saved round and records are restored.

### Requirement: App name
The Android launcher label and every app-name reference in the interface SHALL display Minesweeper in both languages.

#### Scenario: View the application on a Vietnamese device
- **WHEN** Android displays the app label on a device set to Vietnamese and the player opens help in Vietnamese
- **THEN** the launcher and the help title both use the name Minesweeper.
