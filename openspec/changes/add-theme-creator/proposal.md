# Proposal

## Why

The theme picker offers a fixed set of palettes in a fixed order. Players need a way to make an appearance their own and keep the themes they use within easy reach.

## What Changes

- Add a plus button below the last swatch. It expands into the Theme Creator pop-up with every available theme in a horizontally scrollable row.
- Put separate accent and background selectors beside a live preview with automatically derived text. Let players save and apply the new theme from the pop-up, with feedback if the colors are too similar to distinguish covered cells from revealed cells.
- Let players press and hold any swatch, including System, and drag it to a new position. Dropping it immediately updates the main picker.
- Let players tap a custom theme or built-in preset, then press Delete and confirm by name. System remains available and takes over if the player deletes the active theme.
- Save custom themes, deletions, order, and selection across app restarts.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `theme-preferences` covers the management menu, custom palette creation, deletion, ordering, and retention of the resulting theme catalog.

## Impact

- The Compose palette picker gains an anchored pop-up with a reorderable swatch row, inline color selectors, and English and Vietnamese resources.
- Theme resolution, activity startup, `GameViewModel`, and `GameStore` use the same persisted catalog and selected theme. Existing installations retain their saved selection and game.
- Custom palettes use the existing app and board color roles, selection animation, and system bar appearance.
