# App Icon Specification

## Purpose

Give Minesweeper a consistent, recognizable icon across Android launchers and the in-app start screen.

## Requirements

### Requirement: Adaptive launcher artwork
The standard Minesweeper launcher icon SHALL use an adaptive shape with a solid blue background that reaches the edge of the launcher mask. The white mine SHALL retain its current outer silhouette and one blue circular detail. Its core SHALL be solid white around that detail. The launcher SHALL give the mine more inset space than the black-and-white version, and the start screen SHALL show the same colors and artwork at its existing size.

#### Scenario: Inspect the phone launcher icon
- **WHEN** the launcher displays the updated standard Minesweeper icon under a circular or rounded-square mask
- **THEN** the blue background reaches the mask edge and leaves clear space around the entire white mine, whose center shows one round blue detail.

#### Scenario: Inspect the start screen icon
- **WHEN** the player opens the start screen in Light or Dark appearance
- **THEN** the icon uses the same silhouette, blue background, and round blue detail as the standard launcher icon.
