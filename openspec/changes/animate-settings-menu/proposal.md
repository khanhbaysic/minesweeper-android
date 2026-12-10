# Proposal

## Why

Settings currently opens a dialog from the start-screen gear and replaces that dialog when a submenu opens. Making the gear, menu, and submenus read as one changing surface will make Settings navigation feel connected, like the transition from Recent Matches to the next-round controls.

## What Changes

- Expand the Settings gear into the main menu and shrink the menu back into the same gear when dismissed.
- Resize the menu background to fit Language, How to Play, and Statistics as their content fades out and in.
- Reverse the transformation when Close returns from a submenu to Settings.
- Add an outline in the active accent color to Close throughout Settings.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `play-screen` gains animated Settings navigation and an accent outline for its Close action.

## Impact

- Affects the start-screen gear, Settings presentation, and the Language, How to Play, and Statistics panels in the Android Compose UI.
- Uses the app's current palette, localized strings, and Android animation preference. Language selection, saved rounds, and records retain their current behavior.
