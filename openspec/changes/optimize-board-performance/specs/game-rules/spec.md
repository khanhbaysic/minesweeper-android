## ADDED Requirements

### Requirement: Efficient board traversal preserves rules
Mine placement and reveal traversal SHALL retain the existing safe opening, clue counts, flag protection, and chord order across all presets and supported saved sizes.

#### Scenario: Open a saved square board or a new Extreme board
- **WHEN** a reveal expands through a connected safe region on either board shape
- **THEN** the opened cells and clues follow the same boundary and flag rules for the dimensions of that round.
