# Theme Preferences Delta

## MODIFIED Requirements

### Requirement: Theme coverage and legibility
Each theme SHALL cover screen surfaces, text, controls, menus, dialogs, board cells, and system bar icon contrast. Covered, revealed, flagged, exploded, and incorrectly flagged cells SHALL remain distinguishable. Revealed clues 1 through 8 SHALL remain readable against their cell background.

#### Scenario: Inspect a lost round in dark mode
- **WHEN** the player views a lost board using dark appearance
- **THEN** visible mines, the explosion, incorrect flags, safe clues, and the next-round controls can be distinguished.

#### Scenario: Use supporting screens in light mode
- **WHEN** the player opens the difficulty menu, help, statistics, or new-round confirmation in light appearance
- **THEN** their backgrounds, text, and controls use readable colors consistent with that appearance.
