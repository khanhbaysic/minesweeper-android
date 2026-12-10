## Why

The current board assigns separate colors to clues, flags, losses, controls, and several surfaces. A smaller palette will give the board a calmer look and make the blue play area the visual focus.

## What Changes

- Give Light and Dark three base colors each. Use one blue accent, one background, and one default foreground.
- Use the accent for unmarked covered cells and primary actions. Use the background for revealed cells and keep the existing colors for clue numbers, flagged cells, and the detonated mine.
- Let text on accent fills use the most readable color from that theme when needed. Distinguish gameplay states with fills and symbols, including the red fill behind the detonated mine.
- Grow the covered board as a single seamless shape during the entrance wave.
- Apply the same palette to the existing start screen, menus, controls, and result panels. System continues to choose between Light and Dark.

## Capabilities

### Modified Capabilities

- `theme-preferences` sets the palette and the contrast rules for both existing appearances.
- `play-screen` applies the palette to board states, controls, and result screens.
- `app-icon` adapts the in-app start emblem to each theme while preserving the launcher artwork.

## Impact

The change affects theme tokens, board drawing, start artwork, dialogs, controls, and the Android launch window. Board rules, saved data, and the appearance chooser continue to apply.
