# Proposal

## Why

The play screen gives secondary information and settings space that could go to the board. Large boards can open partially offscreen. The app currently defaults to a fixed light appearance and offers only Vietnamese.

## What Changes

- Put the mine count, timer, and reveal and flag controls on an icon-led play screen. Move secondary actions and round details into the three-dot menu.
- Fit every new board to the available space and support pinch-to-zoom, two-axis panning, and menu-based zoom controls.
- Default appearance to System and retain existing Light and Dark choices.
- Default language to English, offer Tiếng Việt in the menu, and use Minesweeper as the app name in either language.

## Capabilities

### New Capabilities

- `language-preferences` covers localization, saved language choice, and the app name.

### Modified Capabilities

- `play-screen` defines the streamlined controls and board viewport.
- `theme-preferences` adds System and moves the chooser into the menu. The baseline is in `add-light-dark-themes` and needs to be merged before this change is archived.

## Impact

The change affects the Compose play screen, appearance and language preferences, and Android resources. Existing round snapshots and records remain compatible.
