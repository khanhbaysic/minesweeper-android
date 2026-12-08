# Tasks

## 1. Icon and result layout

- [x] 1.1 Use the original blue and white for the adaptive launcher and start-screen icons. Increase the launcher foreground inset, keep the start-screen icon footprint, and verify the updated build on the connected phone.
- [x] 1.2 Raise the shared next-round controls on portrait win and loss states. Compare the button position and board-to-controls gap with the current layout, and verify short portrait and wide layouts, finished-board zoom, and starting a fresh round.

## 2. Move feedback

- [x] 2.1 Request Android haptic feedback only for a move that newly ends the round in a loss. Verify one request for a direct hit and an incorrect chord, and none for other revealed mines or restored results. Verify the felt pulse and Android's touch-feedback setting on a phone when available.
- [x] 2.2 Add a scale-and-settle animation for each newly appearing mine using the existing distance order. Verify the red origin appears immediately, near mines still appear first, and review and disabled motion show settled icons.
- [x] 2.3 Animate the pressed cell through the existing click interaction. Verify quick taps, flag-mode taps, long-press flagging, pan and pinch cancellation, and disabled animations with stable input bounds.
- [x] 2.4 Verify the outward safe-cell reveal on the first tap and on a matching chord, including with system animations off.
- [x] 2.5 Verify the screen shake, loss zoom-out, and replay fade. Check stable board placement, compact and wide layouts, and motion settings on MuMu.

## 3. Integration checks

- [x] 3.1 Run strict OpenSpec validation, Gradle unit tests, debug assembly, and lint. Check both themes and both languages on Android, and capture the updated launcher icon and portrait result layout.
- [x] 3.2 Verify fades for entering and leaving the board and closing the win history. Verify English and Vietnamese rendering with the bundled Product Sans Medium font.
