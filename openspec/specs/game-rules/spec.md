# Game Rules Specification

## Purpose

Define how a Minesweeper board is generated, how moves affect cells, and how a round ends.

## Requirements

### Requirement: Difficulty presets and first reveal
A fresh board SHALL start as a covered, unflagged rectangle taller than it is wide. The game SHALL place the preset's mines randomly in distinct cells on the first successful reveal, excluding that cell and all its neighbors.

| Difficulty | Rows × columns | Mines |
| --- | --- | --- |
| Easy (Dễ) | 12 × 9 | 10 |
| Medium (Vừa) | 16 × 12 | 24 |
| Hard (Khó) | 22 × 16 | 50 |
| Extreme (Cực khó) | 30 × 20 | 120 |

#### Scenario: First reveal at a corner
- **WHEN** the player opens the top-left cell on a fresh Dễ board
- **THEN** the board contains ten mines outside the top-left 2 × 2 area and the opened cell has zero neighboring mines.

#### Scenario: Start an Extreme round
- **WHEN** the player starts an Extreme game and opens the first cell
- **THEN** the board has 30 rows, 20 columns, and exactly 120 mines outside that cell and its neighbors.

### Requirement: Flags protect covered cells
The game SHALL allow flags only on covered cells, up to the preset's mine count. Removing a flag SHALL make that flag available again.

#### Scenario: Flag before starting
- **WHEN** the player flags a cell on a fresh board and attempts to reveal it
- **THEN** the cell stays covered and flagged, and the board remains ready for its first reveal.

#### Scenario: Flag supply exhausted
- **WHEN** ten flags are placed on Dễ and the player tries to flag another cell
- **THEN** the new cell stays unflagged and the remaining counter stays at zero.

### Requirement: Clues and connected openings
An opened safe cell SHALL count mines in its horizontal, vertical, and diagonal neighbors within the board edges. Opening a zero SHALL reveal the connected unflagged zeros and their unflagged numbered boundary.

#### Scenario: Open a region beside a flag
- **WHEN** a zero region includes a flagged safe neighbor
- **THEN** expansion skips that cell and opens reachable unflagged neighbors, stopping at numbered cells.

### Requirement: Open neighbors of a numbered cell
Tapping an opened nonzero clue SHALL attempt to reveal its covered unflagged neighbors only when the adjacent flag count matches the clue.

#### Scenario: Correct number of flags in the wrong places
- **WHEN** a player taps an opened 2 with two neighboring flags and an unflagged neighboring mine
- **THEN** a mine is opened and the round is lost.

#### Scenario: Too few flags
- **WHEN** the player taps an opened 2 with only one neighboring flag
- **THEN** the board stays unchanged.

### Requirement: End of a round
The game SHALL end in a loss upon opening a mine and in a win upon opening every safe cell. Both outcomes SHALL lock further reveals and flag changes.

#### Scenario: Win without placing flags
- **WHEN** the last covered safe cell is opened and no mines are flagged
- **THEN** the game marks the round won, flags every mine, and shows zero flags remaining.

#### Scenario: Loss records the detonated cell
- **WHEN** the player opens a mine
- **THEN** the game records that cell as the explosion and subsequent board moves have no effect.
