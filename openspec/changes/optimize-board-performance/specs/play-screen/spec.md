## ADDED Requirements

### Requirement: Full-board rendering preserves interaction
The play screen SHALL preserve readable tiles and localized cell actions while viewing the whole board or zooming into it. Press feedback, distance-based reveal motion, and the opening camera transition SHALL retain their existing timing and reduced-motion behavior.

#### Scenario: Interact with an Extreme board at multiple zoom levels
- **WHEN** the player pans and pinches an Extreme board, then taps or long-presses a visible cell
- **THEN** all visible cells remain legible and the selected cell receives the intended reveal or flag action.
