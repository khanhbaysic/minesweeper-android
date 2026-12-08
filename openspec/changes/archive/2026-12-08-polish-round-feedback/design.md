# Design

## Context

The manifest points to a single square vector that the start screen also displays. The portrait result layout stretches the board viewport above a bottom-aligned footer, leaving a large gap when the board already fits horizontally. The loss reveal already uses one animation and distance checks. Board clicks and gesture cancellation already share Compose's cell interaction path.

## Goals and scope

Update the launcher and start-screen artwork, make the result actions easier to reach, and add feedback at the points where the player taps a cell or detonates a mine. Reuse the current round state and layout components so feedback does not require persisted state or changes to saved games.

## Decisions

### Adaptive blue-and-white icon

Use the original blue for both the adaptive launcher background layer and the start-screen icon tile. Build the shared white mine foreground as a solid silhouette with one round cutout that lets the blue show through. Increase the launcher-only foreground inset from 10% to 16% so the shape has more breathing room under circular and rounded-square masks. Keep the start-screen icon footprint. [Android adaptive icons](https://developer.android.com/develop/ui/compose/system/icon_design_adaptive)

### Result controls near the board

Use the same board and controls layout while playing and after a loss. Reserve the replay controls' measured space and display the mode selector there during play. After the reveal and zoom-out, fade in the replay controls while the board stays in place. Center the board and controls together in portrait and place them beside each other in wide layouts. In short viewports, let the board fit the space available after the controls are measured.

### Haptic from a new loss

Detect the transition to a loss in the synchronous move path. Return that outcome to the UI callback so it can request one platform haptic immediately on the current view. Use Android's short context-click effect to give the detonation one tactile pulse across supported versions. Call the view feedback API with its default flags so Android respects touch feedback. Keeping the request in the move path prevents replay during recomposition, rotation, Back, restoration, and the mine animation. [Android haptics API](https://developer.android.com/develop/ui/views/haptics/haptics-apis)

### Board motion

Drive mine appearance from the existing wave geometry and a shared animation clock. Give each mine a short icon-only scale-and-settle phase starting at its existing reveal threshold. Draw the red origin immediately and keep the current reveal order. Read icon scale in a graphics layer, which keeps the spacing and input bounds stable as the symbols animate. Keep feedback complete after restoration and when system animations are disabled.

Use the cell's existing `combinedClickable` interaction source for a small inward press and return to normal on release. Keep quick accepted taps visibly responsive and clear the press on cancellation. Draw the motion on the cell's visual content so pan, pinch, chord, and long-press flagging retain their existing input and semantics.

Animate newly opened safe tile colors and clues with a short distance-based delay measured from the tapped cell. Use the same reveal transition for the first opening, later flood fills, and chords. Cells already open when the board is composed start at their final appearance.

At detonation, briefly translate the screen side to side while the existing mine wave plays. If the board is zoomed, ease the scale and pan back to a centered fit. When the animation completes, leave the full board available for review and manual zoom.

### Screen transitions and typography

Crossfade the content when entering or leaving the board. Fade in the win history and fade it out on Close as the replay actions appear. Keep outgoing content out of touch and accessibility navigation.

Set the supplied Product Sans Medium font in the Android and Compose themes. Preserve Material 3 type sizes and use the font for labels and clues in both languages. Use fixed-width digits for counters and times.

## Risks and trade-offs

- A centered portrait result can change the viewport size. Measure the controls before the board slot and verify full-board fit, zoom, and panning after the change.
- Layered vector paths can leave rectangular holes where they overlap. Verify the solid white center at launcher size and under the affected phone's mask.
- A loss animation interrupted by Back or a configuration change can leave stale presentation state. Keep the existing round-scoped completion behavior and verify that restoration cannot trigger a second haptic.

## Migration plan

The changes apply to the existing app package and stored rounds. Archive the earlier UI changes through `add-round-screens` before archiving this delta so result requirements merge in implementation order.
