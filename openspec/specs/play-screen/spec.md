# Play Screen Specification

## Purpose

Describe how players operate and inspect the board on the Vietnamese Android screen.

## Requirements

### Requirement: Board input
The screen SHALL support tap to reveal and long press to toggle a flag. Flag mode SHALL make taps on covered cells toggle flags while retaining the numbered-cell action on opened clues.

#### Scenario: Switch between flagging and opening
- **WHEN** the player enables flag mode and taps a covered cell twice with flags available
- **THEN** the first tap places a flag and the second removes it. The cell stays covered.

#### Scenario: Inspect a cell with accessibility services
- **WHEN** a player focuses a cell
- **THEN** its description gives its one-based row and column and its visible state, including the clue for a revealed numbered cell.

### Requirement: Board size and navigation
The screen SHALL offer three zoom levels, Gọn, Lớn, and Rất lớn, with Lớn initially selected. The board SHALL support horizontal scrolling when it overflows. The flag-mode and new-game controls SHALL stay at the bottom while the content scrolls vertically.

#### Scenario: Enlarge an active board
- **WHEN** the player presses + from Lớn
- **THEN** Rất lớn is selected, further enlargement is disabled, and the same board can be explored by scrolling. Pressing − returns to Lớn.

### Requirement: Round information and help
The screen SHALL show the round status, mine count minus placed flags, elapsed minutes and seconds, best time for the selected difficulty, and revealed safe cells out of total safe cells. It SHALL provide Vietnamese instructions and a statistics view for all difficulties.

#### Scenario: First visit
- **WHEN** a new player views a fresh Dễ game
- **THEN** the screen shows 10 remaining mines, 00:00 elapsed, a dash for the missing record, and 0 of 71 safe cells open.

### Requirement: Replace an active board
The screen SHALL request confirmation before starting a new round or changing difficulty during play. Starting a new round from a ready or finished board SHALL take effect immediately.

#### Scenario: Cancel a difficulty change
- **WHEN** the player selects Khó during a Dễ round and chooses Chơi tiếp
- **THEN** the current Dễ round continues with its existing layout and progress.

#### Scenario: Confirm a difficulty change
- **WHEN** the player confirms the same change
- **THEN** a fresh Khó board appears with zero elapsed time and flag mode off.

### Requirement: Result and board review
The screen SHALL offer replay at the current difficulty or review of the finished board after a win or loss.

#### Scenario: Inspect a loss
- **WHEN** the player chooses Xem bàn cờ after hitting a mine
- **THEN** the screen displays all mines, highlights the detonated mine, and marks flags placed on safe cells as incorrect.
