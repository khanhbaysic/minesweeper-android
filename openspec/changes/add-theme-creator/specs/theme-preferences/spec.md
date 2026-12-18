# Theme Preferences Delta

## ADDED Requirements

### Requirement: Theme management menu
The theme column SHALL end with a plus button. Pressing it SHALL morph the column into Theme Creator for a new slot. The morph SHALL reverse on dismissal. A long press on a swatch SHALL slide an icon-only Edit and Delete menu out to its left while the finger is still down. The controls SHALL use the selected language and expose accessible names and states.

#### Scenario: Hold a swatch before dragging
- **WHEN** the player releases a hold without movement
- **THEN** the menu remains open. Starting a drag instead dismisses the menu for the rest of that gesture.

#### Scenario: Open the pop-up after the last swatch
- **WHEN** the player scrolls to the end of the theme column on a compact screen and presses the plus button
- **THEN** the new slot's color selectors, preview, and Save action are reachable within the safe area, and the theme column and board retain their positions.

#### Scenario: Dismiss the pop-up
- **WHEN** the player presses Android Back or taps outside the pop-up with no confirmation or color control open above it
- **THEN** the picker panel returns to its previous position and scroll offset, retains the current theme selection, and discards any unsaved color draft. Keyboard focus returns to the plus with an outline, and touch dismissal leaves its background clear.

#### Scenario: Open with Android animations disabled
- **WHEN** the player presses the plus button with Android animations disabled
- **THEN** the pop-up opens immediately.

### Requirement: Create a custom theme
The panel SHALL show separate selectors for an opaque accent and background, with a preview beside the selectors. Each selector SHALL open a page with a color wheel, brightness, and exact hex entry. Choosing a color SHALL return to the preview and update it. Saving a new slot SHALL append a distinctly identified swatch to the picker before the plus button and apply it through the standard theme transition.

#### Scenario: Adjust the two color selectors
- **WHEN** the player opens the Accent or Background page, chooses a color on the wheel, and uses the chosen color
- **THEN** the preview shows both draft colors and derived text, and the selected theme ID stays active.

#### Scenario: Edit an existing slot
- **WHEN** the player presses Edit on a preset or custom swatch's menu
- **THEN** its colors load in Theme Creator and the selected theme stays active. Saving keeps the edited swatch's identity and position.

#### Scenario: Name a save slot
- **WHEN** the player opens an editable slot
- **THEN** its current name appears in an editable field. Presets start with their localized names and a new slot starts with the localized “New Theme” name. Saving a rename updates the swatch and its menu while preserving the slot's colors, order, and ID.

#### Scenario: Preview edits across the app
- **WHEN** the player changes the active theme's draft color, including while using the color wheel
- **THEN** the app SHALL ease into the draft palette using the normal 400 ms theme transition. The stored colors SHALL stay in effect for persistence until Save.

#### Scenario: Edit an inactive theme
- **WHEN** the player edits or saves an inactive theme
- **THEN** the editor shows that slot's draft colors and the app keeps the selected palette. Switching to the edited theme applies its saved palette.

#### Scenario: Revert an edit
- **WHEN** the player selects Revert
- **THEN** the app SHALL ease back to the last saved colors and Theme Creator SHALL remain open with the saved colors loaded.

#### Scenario: Prevent duplicate slots
- **WHEN** the draft has the same accent and background as another available theme, or matches the edited slot without changes
- **THEN** Save is disabled. The player can adjust either color to save a distinct pair.

#### Scenario: Save the previewed colors
- **WHEN** the player selects the trailing plus, chooses a distinct pair of opaque colors, and saves the preview
- **THEN** the picker shows both chosen colors in the new swatch and marks it selected, and the app uses the previewed palette across screens.

#### Scenario: Cancel creation
- **WHEN** the player changes either color and dismisses the pop-up without saving the draft
- **THEN** the draft is discarded, the app returns to the saved palette, and any completed reorders or deletions stay in effect.

### Requirement: Custom theme legibility
A saved theme SHALL preserve the two chosen opaque colors, including matching colors. Derived text SHALL achieve at least 4.5:1 contrast on its settled background surfaces, including revealed clues and primary actions. The active selection ring SHALL achieve at least 3:1 contrast on the picker surface.

#### Scenario: Save matching colors
- **WHEN** the player chooses the same opaque color for the accent and background and the pair is unique in the catalog
- **THEN** Save is available and reopening the slot shows the exact pair.

#### Scenario: Preview distinct light and dark pairs
- **WHEN** the player changes the accent or background to another valid color pair
- **THEN** the preview updates the palette and automatically adjusts the accent-tinted text to maintain readable contrast.

### Requirement: Delete a theme
Delete in the swatch menu SHALL remove its theme immediately and animate the remaining swatches into place in their existing relative order. System SHALL remain selectable as an appearance and protected from editing and deletion.

#### Scenario: Select a slot and press Delete
- **WHEN** the player holds and releases a deletable swatch without dragging and presses Delete
- **THEN** that swatch disappears and the remaining swatches animate into place.

#### Scenario: Tap System in the pop-up
- **WHEN** the player opens System's swatch menu
- **THEN** editing and deletion are unavailable, and the current appearance stays active.

#### Scenario: Delete the active theme
- **WHEN** the player presses Delete on the active custom or built-in theme
- **THEN** the theme disappears, System is selected immediately, and the app transitions to the System palette.

#### Scenario: Delete an inactive theme
- **WHEN** the player presses Delete on a different theme
- **THEN** the theme disappears and the active selection and palette stay the same.

#### Scenario: Dismiss the swatch menu
- **WHEN** the player dismisses the menu without selecting either action
- **THEN** the target theme stays in the picker and the selection stays the same.

#### Scenario: System is the only visible theme
- **WHEN** the player opens theme management after deleting every other theme
- **THEN** the row shows System and the trailing plus. The player can create a slot, and System has no delete or move action.

### Requirement: Reorder visible themes
The player SHALL be able to press and hold any swatch, including System, then drag it vertically in the picker. Neighboring swatches SHALL shift into their provisional positions during the drag. A completed drop SHALL persist the order while keeping the currently selected theme active.

#### Scenario: Move a custom theme among built-in themes
- **WHEN** the player holds and drags a custom swatch to a position before a built-in preset, then releases it
- **THEN** the picker shows the custom theme before that preset, the same theme stays selected, and the plus button stays below the final swatch.

#### Scenario: Move the System swatch
- **WHEN** the player holds and drags System away from the first position
- **THEN** it appears in its new position and continues to preview the device palette.

#### Scenario: Reach swatches outside the visible column
- **WHEN** the swatches extend beyond the height of the picker
- **THEN** the player can swipe to browse or hold a dragged swatch near the top or bottom to scroll toward an offscreen drop position.

#### Scenario: Cancel a drag
- **WHEN** the drag is interrupted before drop
- **THEN** the row returns to the last saved order.

#### Scenario: Reorder with assistive input
- **WHEN** the player invokes a swatch's move-earlier or move-later action with a screen reader or keyboard
- **THEN** the swatch moves one position when possible, and the picker reflects the new order.

## MODIFIED Requirements

### Requirement: Manual theme selection
A top-right palette button SHALL toggle a theme column that opens downward on the start, play, and result screens. Each swatch SHALL show an accent circle inside a background circle. A thick ring and accessible state SHALL mark the selection. The default picker SHALL offer System, Light, Dark, Iris, Rose, Copper, Mint, Nebula, Seabed, and Wine in that order. Theme selection SHALL ease the background, accent, and text colors together over 400 ms at the default Android animation speed.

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
- **WHEN** a player selects Iris, Rose, Copper, Mint, Nebula, Seabed, or Wine and restarts the app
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
