# Proposal

## Why

The phone launcher displays the current icon in a white surround, and the replay controls sit close to the bottom of the result screen. A clear response to a cell tap and a stronger cue for the mine that ends the round will make both actions easier to read.

## What Changes

- Use the original blue and white on the adaptive launcher and start-screen icons. Keep a clean white mine with one blue circular detail. Give the launcher mine more room within the blue mask.
- Keep the difficulty selector and New Game close to the finished board. Reserve their space and fade them in after a loss to keep the board steady.
- Give one brief haptic pulse and screen shake at detonation. Ease a zoomed board back to full view during the mine reveal.
- Animate tapped tiles and newly revealed safe tiles, including the first opening and successful chord. Keep the mine icons popping into view in outward order.
- Fade between the start screen and play, and when opening or closing the win history. Respect Android animation and touch-feedback settings.
- Use the supplied Product Sans Medium font for English and Vietnamese UI text, with fixed-width counters and times.

## Capabilities

### New Capabilities

- `app-icon` covers the launcher mask, the simplified artwork, and matching start-screen branding.

### Modified Capabilities

- `play-screen` covers result controls, transitions, typography, and visual and haptic feedback on the board.
- `theme-preferences` covers the legibility of the updated loss controls.

## Impact

The change affects Android launcher resources and the Compose start screen, result layout, and board presentation. It also needs a one-shot haptic event from the move that ends a round. The existing `add-round-screens` change is the baseline for the result flow and radial reveal.
