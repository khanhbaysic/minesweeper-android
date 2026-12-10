# Design

## Context

`StartScreen` places the gear in its action column, which can move between portrait and wide layouts. `MinesweeperApp` holds the selected Settings page in saveable state and renders each page in its own Material dialog. Those dialog windows do not share a layout coordinate system with the gear. The result controls already use Compose shared bounds and fades over roughly half a second.

## Goals / Non-Goals

**Goals**

- Keep the gear's layout position stable and animate the Settings surface from its actual on-screen bounds.
- Keep shape motion and content opacity independent so text stays at its normal size.
- Preserve modal navigation, palette roles, localized content, and the existing saveable page state.

**Non-Goals**

- Changes to new-round confirmation, result controls, the theme picker, or persisted game data.

## Decisions

1. **Present Settings in the start screen's Compose window.** Keep the start-screen gear slot measured in both states and place the Settings overlay above the main UI in a common coordinate space. The closed endpoint comes from the gear slot. Use a safe-area-constrained centered panel for the open endpoint. The overlay keeps a dimming layer with outside-tap dismissal, so the presentation retains its modal behavior and the layouts beneath it stay steady.
2. **Drive the surface and contents from the selected page.** Use the existing saveable page state as the transition target, with a closed state for the gear. Reuse the timing of the round controls as a starting point, approximately 480 ms for bounds with an earlier fade-out and a staggered fade-in. Animate the visible surface's measured bounds and corner shape. Render each page at its own normal text sizes and clip the fading contents to the animated surface. Measure toward the destination using stable viewport constraints so the animation itself cannot change text wrapping or repeatedly move the target. Use Compose's animation duration scale for both bounds and fades.
3. **Give all pages one panel layout.** Extract the existing dialog bodies into the animated host. Constrain each page to the available width and height, with a scrollable body and a Close action outside the scroll region. Route Close, Back, and outside taps to the parent page, with the root returning to the gear. Selecting a language still applies it immediately and returns to Settings in the new language. Keep the existing new-round confirmation dialog independent of this host.
4. **Use the existing palette for styling.** Use the default gray Resume outline color for the gear outline, moving panel border, and palette button. Keep the readable accent tone for titles, Statistics difficulty headings, and the Close outline. Render the gear separately from the fading page content so it can travel continuously between the collapsed button and the space beside the Settings title. Keep the existing foreground roles for body text and Close.

## Risks / Trade-offs

- A shared surface spans the gear and overlay. Remeasure the gear when its position changes, including on rotation, and render a restored page at its current measured bounds.
- Fading pages can coexist briefly. Disable outgoing input and hide outgoing semantics from accessibility services. Keep background controls out of the modal's touch and focus path until it closes, then return focus to the gear when appropriate.
- Long help and statistics text could exceed the screen height at large font sizes. Keep the body scrollable within the safe area and test that Close stays visible.
- Interrupted navigation can leave stale geometry or clicks if each step runs its own job. Retarget the single transition from its current visual state so input, scrim, and panel settle together.
