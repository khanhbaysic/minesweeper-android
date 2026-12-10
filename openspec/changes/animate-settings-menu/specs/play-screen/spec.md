# Spec Delta

## ADDED Requirements

### Requirement: Settings panel transitions
Settings SHALL open by expanding a rounded surface from the start-screen gear. The same surface SHALL resize to fit the selected Settings page as the outgoing content fades out and the incoming content fades in. Dismissing Settings SHALL shrink the surface back to the gear. These transitions SHALL honor Android's animation setting.

#### Scenario: Open Settings from the gear
- **WHEN** the player taps the gear on the start screen
- **THEN** the gray outline around the gear expands into the panel border. The gear stays visible and moves to the left of the Settings title as the title, rows, and Close action fade in without shifting the start-screen controls.

#### Scenario: Open a Settings submenu
- **WHEN** the player selects Language, How to Play, or Statistics
- **THEN** the outlined surface smoothly resizes to fit the selected submenu while the Settings content and gear fade out and the submenu content fades in, with motion similar to Recent Matches transforming into the next-round controls.

#### Scenario: Return from a submenu
- **WHEN** the player presses Close, presses Android Back, or taps outside a submenu
- **THEN** the submenu content fades out, the surface resizes to the main menu, and the Settings content fades back in.

#### Scenario: Close the main menu
- **WHEN** the player presses Close, presses Android Back, or taps outside the main Settings menu
- **THEN** the content fades out and the gear travels back to its start-screen position while the panel border contracts into the outline around it.

#### Scenario: Follow navigation with animations disabled
- **WHEN** the player opens Settings, changes pages, or dismisses it with Android animations disabled
- **THEN** the destination appears immediately with its controls available.

#### Scenario: Read a longer submenu on a compact screen
- **WHEN** a submenu's content exceeds the available space
- **THEN** its panel fits within the safe area and the body scrolls while Close remains reachable.

#### Scenario: Navigate during a transition
- **WHEN** the player navigates while a Settings transition is in progress
- **THEN** the surface settles at the latest destination, outgoing controls can no longer be activated, and the underlying start-screen controls stay inactive until Settings has closed.

### Requirement: Settings Close outline
Close SHALL have an outline derived from the active accent on the main Settings menu and on each submenu.

#### Scenario: Compare Settings actions in different themes
- **WHEN** the player opens Settings or any submenu in different theme palettes
- **THEN** Close has an outline that follows the active accent and is distinguishable from the panel background.
