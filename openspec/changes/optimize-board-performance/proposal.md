## Why

Extreme shows up to 600 cells at once. The player reported smoother camera movement when zoomed in than when the whole board was visible. The board should require less work to draw, and moves should leave more time for input and rendering.

## What Changes

- Simplify tile drawing and let unchanged cells skip updates.
- Share the reveal timeline and cache mine geometry.
- Serialize session saves in order off the UI thread and reduce allocations in game rules.
- Keep each verified stage in a separate commit. Consider a Canvas board if device measurements still show a rendering bottleneck after the targeted fixes.

## Capabilities

### Modified Capabilities

- `play-screen` improves board drawing and animation scheduling while preserving input and accessible cell actions.
- `session-and-records` moves snapshot encoding off the gameplay thread while preserving recovery and records.
- `game-rules` preserves existing results while reducing temporary allocations.

## Impact

The changes affect the Compose board, Android state collection, local session storage, and pure Kotlin game rules. The existing supported formats and difficulty presets continue to apply.
