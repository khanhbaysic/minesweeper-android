# Proposal

## Why

The theme picker offers a fixed set of palettes in a fixed order. Players need a way to make an appearance their own and keep the themes they use within easy reach.

## What Changes

- Add a plus button below the last swatch. It opens a new slot as the picker panel morphs into Theme Creator.
- Give each color a wheel page, a brightness control, and exact hex entry. Show the chosen colors beside the selectors when the player returns to the preview.
- Save new slots and update existing preset or custom slots. Reject duplicate pairs and allow any two opaque colors, including matching colors.
- Let players rename presets and custom slots. Presets start with their existing names, and new slots start with “New Theme.”
- Preview edits to the active theme across the app using the normal theme transition. Edits to another theme stay in its editor until saved and applied by switching to it. Revert restores the saved colors while keeping the editor open.
- Let players drag any swatch in the picker, including System, while surrounding swatches move out of its way. Save the order on drop.
- A long press opens an icon menu beside the swatch while the finger is still down. Starting to drag dismisses it. Edit opens that slot and preserves the current selection. Delete removes it and animates the remaining swatches. System follows the device and takes over if the player deletes the active theme.
- Retain slot colors, deletions, order, and selection across app restarts.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `theme-preferences` covers the management menu, custom palette creation, deletion, ordering, and retention of the resulting theme catalog.

## Impact

- The Compose palette picker gains reorderable swatches, a contextual action menu, color wheel pages, and English and Vietnamese resources.
- Theme resolution, activity startup, `GameViewModel`, and `GameStore` use the same persisted catalog and selected theme. Existing installations retain their saved selection and game.
- Custom palettes use the existing app and board color roles, selection animation, and system bar appearance.
