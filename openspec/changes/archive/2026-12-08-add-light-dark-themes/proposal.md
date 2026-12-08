# Proposal

## Why

The game currently uses a fixed light palette. Players need a choice of light or dark presentation so they can select a comfortable appearance while keeping clues and board states easy to distinguish.

## What Changes

- Add a sun/moon action in the game header with a Vietnamese chooser labelled “Giao diện” and options “Sáng” and “Tối”.
- Apply the selection immediately across the board, controls, dialogs, and Android system bars.
- Save the selected mode locally and restore it when the app launches.
- Define coordinated light and dark palettes for covered cells, opened cells, flags, clues, explosions, and incorrect flags.
- Keep the active round, zoom, flag mode, timer, and records intact when changing appearance.

The proposed default is light. Theme selection is a manual choice between the two modes.

## Capabilities

### New Capabilities

- `theme-preferences` owns manual appearance selection, persistence, readable presentation, and safe switching during play.

### Modified Capabilities

## Impact

- `ui/MinesweeperApp.kt` gains the chooser and consumes theme roles in place of fixed colors.
- A small `ui/theme/` package defines both Material 3 schemes and board-specific colors.
- `GameUiState` and `GameViewModel` expose the saved theme and a selection action.
- `data/GameStore.kt` stores the theme preference alongside existing local preferences.
- `MainActivity.kt` updates system bar styling for the selected mode.
- Existing Compose, Material 3, StateFlow, and SharedPreferences dependencies support the feature.
