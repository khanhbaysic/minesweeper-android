## MODIFIED Requirements

### Requirement: Theme coverage and legibility
Light and Dark SHALL use a blue accent, a background, and a default text color for app-owned UI. Light SHALL default to black text and Dark to white. Text MAY use another color from the palette for contrast. Clues, flag states, and the detonated mine SHALL retain their existing board colors. Compositing with the palette colors SHALL support translucency, disabled states, and motion. The system bars SHALL use appropriate icon contrast.

#### Scenario: Inspect a lost round in dark mode
- **WHEN** the player views a lost board in Dark
- **THEN** the detonated mine retains its red fill, flagged cells retain their yellow fill, incorrect flags keep their slashed symbol and original colors, and the safe clues retain their original colors.

#### Scenario: Use supporting screens in light mode
- **WHEN** the player opens the difficulty menu, help, statistics, or new-round confirmation in Light
- **THEN** the background, labels, actions, and selection indicators use the active palette and remain readable.

#### Scenario: Read the board and primary actions
- **WHEN** the player reads a revealed clue, the start prompt, or a primary action in either appearance
- **THEN** the text and its immediate background have at least 4.5:1 contrast and each clue retains its original foreground in that appearance.

#### Scenario: Follow the system appearance
- **WHEN** the player uses System and the device changes between light and dark
- **THEN** the app switches to the corresponding three-color palette.
