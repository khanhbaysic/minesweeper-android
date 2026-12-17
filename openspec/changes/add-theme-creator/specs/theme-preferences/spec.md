# Theme Preferences Delta

## ADDED Requirements

### Requirement: Theme management menu
The theme column SHALL end with a plus button that expands from its position into the Theme Creator pop-up. The pop-up SHALL show every available theme in a horizontally scrollable swatch row ordered like the main picker, the color selectors with their preview, and a Delete theme action. The controls SHALL use the selected app language and expose accessible names and relevant states.

#### Scenario: Open the pop-up after the last swatch
- **WHEN** the player scrolls to the end of the theme column on a compact screen and presses the plus button
- **THEN** the swatch row, color selectors, preview, and actions are reachable within the safe area, and the theme column and board retain their positions.

#### Scenario: Dismiss the pop-up
- **WHEN** the player presses Android Back or taps outside the pop-up with no confirmation or color control open above it
- **THEN** the plus button returns, the theme picker stays open with the current selection, and any unsaved color draft is discarded.

#### Scenario: Open with Android animations disabled
- **WHEN** the player presses the plus button with Android animations disabled
- **THEN** the pop-up opens immediately.

### Requirement: Create a custom theme
The pop-up SHALL show separate selectors for an opaque accent and background, with a live preview beside the selectors. The preview SHALL show both colors and automatically derived text. Saving SHALL append a distinctly identified swatch to both the pop-up row and the main picker, above the plus button, and apply it through the standard theme transition.

#### Scenario: Adjust the two color selectors
- **WHEN** the player opens Theme Creator and changes either color
- **THEN** the adjacent preview updates immediately with both colors and the derived text, while the currently applied theme stays active.

#### Scenario: Save the previewed colors
- **WHEN** the player chooses a valid accent and background and saves the preview
- **THEN** the picker shows both chosen colors in the new swatch and marks it selected, and the app uses the previewed palette across screens.

#### Scenario: Cancel creation
- **WHEN** the player changes either color and dismisses the pop-up without saving the draft
- **THEN** the draft is discarded, and any completed reorders or confirmed deletions stay in effect.

### Requirement: Custom theme legibility
A saved custom theme SHALL preserve the two chosen colors, with at least 3:1 contrast between them. Derived text SHALL achieve at least 4.5:1 contrast on its settled background surfaces, including revealed clues and primary actions. The active selection ring SHALL achieve at least 3:1 contrast on the picker surface.

#### Scenario: Choose colors that are too similar
- **WHEN** the chosen accent and background provide less than 3:1 contrast
- **THEN** the pop-up explains that the player needs to adjust one of the colors and prevents saving until the pair meets the threshold.

#### Scenario: Preview distinct light and dark pairs
- **WHEN** the player changes the accent or background to another valid color pair
- **THEN** the preview updates the palette and automatically adjusts the accent-tinted text to maintain readable contrast.

### Requirement: Delete a theme
The player SHALL be able to tap a custom theme or built-in preset in the horizontal row to mark it for deletion. The Delete button SHALL be enabled only for a marked deletable theme and SHALL open a confirmation naming that theme. System SHALL remain selectable as an appearance and protected from deletion. The row and main picker SHALL remove a deleted theme immediately and keep the remaining themes in the same relative order.

#### Scenario: Mark a theme and press Delete
- **WHEN** the player taps a deletable swatch in the pop-up
- **THEN** the pop-up identifies the marked theme visually and through accessibility, the current appearance stays active, and pressing Delete asks for confirmation of the marked theme.

#### Scenario: Tap System in the pop-up
- **WHEN** the player taps System in the horizontal row
- **THEN** the Delete button is unavailable and the current appearance stays active.

#### Scenario: Delete the active theme
- **WHEN** the player confirms deletion of the active custom or built-in theme
- **THEN** the theme disappears, System is selected immediately, and the app transitions to the System palette.

#### Scenario: Delete an inactive theme
- **WHEN** the player confirms deletion of a different theme
- **THEN** the theme disappears and the active selection and palette stay the same.

#### Scenario: Cancel deletion
- **WHEN** the player dismisses the confirmation
- **THEN** the target theme stays in the picker and the selection stays the same.

#### Scenario: System is the only visible theme
- **WHEN** the player opens theme management after deleting every other theme
- **THEN** the row shows System, the color selectors and preview are available, and there is no available delete or move action.

### Requirement: Reorder visible themes
The player SHALL be able to press and hold any swatch, including System, then drag it horizontally to a new position in the pop-up. The row SHALL show where the swatch will land. A completed drop SHALL update both theme views immediately and persist the order while keeping the currently selected theme active.

#### Scenario: Move a custom theme among built-in themes
- **WHEN** the player holds and drags a custom swatch to a position before a built-in preset, then releases it
- **THEN** both theme views show the custom theme before that preset, the same theme stays selected, and the plus button stays below the final swatch in the main picker.

#### Scenario: Move the System swatch
- **WHEN** the player holds and drags System away from the first position
- **THEN** it appears in its new position and continues to preview the device palette.

#### Scenario: Reach swatches outside the visible row
- **WHEN** the swatches extend beyond the width of the pop-up
- **THEN** the player can swipe horizontally to browse or hold a dragged swatch near either edge to scroll toward an offscreen drop position.

#### Scenario: Cancel a drag
- **WHEN** the drag is interrupted before drop
- **THEN** the row returns to the last saved order.

#### Scenario: Reorder with assistive input
- **WHEN** the player invokes a swatch's move-earlier or move-later action with a screen reader or keyboard
- **THEN** the swatch moves one position when possible, and both theme views reflect the new order.

## MODIFIED Requirements

### Requirement: Manual theme selection
A top-right palette button SHALL toggle a theme column that opens downward on the start, play, and result screens. Each swatch SHALL show an accent circle inside a background circle. A thick ring and accessible state SHALL mark the selection. The default picker SHALL offer System, Light, Dark, Iris, Rose, Copper, Mint, Galaxy, and Seabed in that order. Theme selection SHALL ease the background, accent, and text colors together over 400 ms at the default Android animation speed.

#### Scenario: Switch to dark appearance
- **WHEN** the player selects Dark while using a light appearance
- **THEN** the still-open picker moves the selection ring to Dark immediately, and the screen colors ease into Dark.

#### Scenario: Switch to light appearance
- **WHEN** the player selects Light while using a dark appearance
- **THEN** the still-open picker moves the selection ring to Light immediately, and the screen colors ease into Light.

#### Scenario: Return to System
- **WHEN** the player selects System while a manual theme is active
- **THEN** the System swatch previews the device palette and receives the selection ring immediately. The game and window ease into the corresponding colors, and the system bar icons follow the displayed background.

#### Scenario: Select another theme during a transition
- **WHEN** the player taps a different theme before the previous color transition completes
- **THEN** the selection ring moves to the latest choice and the screen colors continue from their current values toward that theme.

#### Scenario: Dismiss the chooser
- **WHEN** the player toggles the palette button again or dismisses the picker with Android Back
- **THEN** the column slides upward and the current theme remains selected.

#### Scenario: Browse on a compact screen
- **WHEN** the screen is too short to show every swatch at once
- **THEN** the column scrolls vertically so every option remains reachable. The header remains visible and every swatch stays within the safe area.

#### Scenario: Open the picker over the board
- **WHEN** the palette column overlaps the board
- **THEN** the board is faintly visible through the panel, while the swatches retain their solid colors and selection ring.

#### Scenario: Use the chooser with accessibility settings
- **WHEN** a player uses a screen reader or disables Android animations
- **THEN** the palette button exposes its expanded state, each swatch announces its localized name and selection state, and the picker and theme changes respond immediately when animations are disabled.

### Requirement: Retained appearance preference
The app SHALL retain the selected theme and the theme catalog across new rounds, difficulty changes, activity recreation, and app restarts. An absent, unrecognized, or unavailable preference SHALL select System. System SHALL follow device Material You colors and light or dark appearance on Android 12 and newer. Earlier versions SHALL use built-in Light or Dark for System. Manual themes SHALL retain their colors across device appearance changes and app upgrades.

#### Scenario: Open an existing installation
- **WHEN** the app launches on a device using dark appearance with a saved game and no theme preference
- **THEN** the first rendered play screen uses dark appearance and displays the saved round.

#### Scenario: Restart after choosing dark
- **WHEN** the player selects Dark and restarts the app on a device using light appearance
- **THEN** dark appearance is active on the first rendered play screen.

#### Scenario: Follow a device appearance change
- **WHEN** the player's appearance is set to System and the device changes appearance while the app is open
- **THEN** the play screen, System swatch, and system bars update to match the device.

#### Scenario: Use a new device color palette
- **WHEN** Android applies a different Material You palette on a supported device
- **THEN** the System swatch reflects the new device colors wherever it appears. If System is selected, the app also uses the new palette without replacing the round.

#### Scenario: Honor a manual override
- **WHEN** the device changes appearance while the player has selected a manual theme
- **THEN** the app continues using the selected theme.

#### Scenario: Upgrade with a manual selection
- **WHEN** the player upgrades from a version with a saved built-in theme preference
- **THEN** the app retains that selection, its existing colors, and the default theme order.

#### Scenario: Recover an unrecognized preference
- **WHEN** the app loads a saved theme value that it cannot resolve to a visible theme
- **THEN** it follows the device appearance and restores any readable saved game and records.

#### Scenario: Restart after choosing a new theme
- **WHEN** a player selects Iris, Rose, Copper, Mint, Galaxy, or Seabed and restarts the app
- **THEN** the start screen and the resumed or new round use the selected theme, and its swatch retains the selection ring.

#### Scenario: Follow System after deleting Light and Dark
- **WHEN** the player deletes the Light and Dark presets and uses System on a device running Android 11 or earlier
- **THEN** System continues to follow the device's light or dark appearance using the corresponding palette, and both deleted swatches stay absent.

#### Scenario: Restart after managing themes
- **WHEN** a player creates and selects a custom theme, deletes another theme, reorders the picker, and restarts the app
- **THEN** the first rendered screen uses the custom palette, the same swatch is selected, the deleted theme is absent, and the visible themes appear in the saved order.

### Requirement: Continue play while changing appearance
Managing themes or changing appearance through the chooser or through a device change in System mode SHALL preserve the board layout, opened cells, flags, difficulty, zoom, pan position, flag mode, and records. The elapsed timer SHALL continue according to the foreground play-time rule. Selecting the current appearance preference SHALL have no additional game effect.

#### Scenario: Change theme during play
- **WHEN** the appearance changes with flags placed, an enlarged and panned board, and an active timer
- **THEN** the viewport, flag mode, and board state persist, attempts and wins stay the same, and the timer continues without resetting.

#### Scenario: Change theme after a win
- **WHEN** the appearance changes while the player reviews a won round
- **THEN** the round stays won and locked, its elapsed time stays fixed, and its win and best-time records are retained.

#### Scenario: Manage themes during play
- **WHEN** the player creates, deletes, or reorders themes with the board open
- **THEN** the management controls consume their gestures without opening or flagging cells, and the current round and its viewport remain in place.
