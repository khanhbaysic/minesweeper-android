# App Icon Specification

## Purpose

Give Minesweeper a consistent, recognizable icon across Android launchers and the in-app start screen.

## Requirements

### Requirement: Adaptive launcher artwork
The standard Minesweeper launcher icon SHALL use an adaptive shape with a solid white background that reaches the edge of the launcher mask. The black mine SHALL retain its outer silhouette and white circular detail, with a gray shadow offset down and to the right. The in-app start emblem SHALL retain the mine silhouette, circular detail, and size while using the active appearance's palette.

#### Scenario: Inspect the phone launcher icon
- **WHEN** the launcher displays the standard Minesweeper icon under a circular or rounded-square mask
- **THEN** the white background reaches the mask edge and leaves clear space around the black mine and its gray shadow, and the mine shows one round white detail.

#### Scenario: Inspect the start screen icon
- **WHEN** the player opens the start screen in Light or Dark appearance
- **THEN** the in-app emblem uses the same mine silhouette and circular detail in colors from the active palette.
