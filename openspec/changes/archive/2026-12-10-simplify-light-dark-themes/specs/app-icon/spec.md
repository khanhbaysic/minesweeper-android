## MODIFIED Requirements

### Requirement: Adaptive launcher artwork
The standard Minesweeper launcher icon SHALL use an adaptive shape with a solid blue background that reaches the edge of the launcher mask. The white mine SHALL retain its current outer silhouette, inset spacing, and one blue circular detail. The in-app start emblem SHALL retain the mine silhouette, circular detail, and size while using the active appearance's palette.

#### Scenario: Inspect the phone launcher icon
- **WHEN** the launcher displays the standard Minesweeper icon under a circular or rounded-square mask
- **THEN** the blue background reaches the mask edge and leaves clear space around the entire white mine, whose center shows one round blue detail.

#### Scenario: Inspect the start screen icon
- **WHEN** the player opens the start screen in Light or Dark appearance
- **THEN** the in-app emblem uses the same mine silhouette and circular detail in colors from the active palette.
