# Design

## Context

`BoardViewport` holds the current zoom and pan, and its Compose saver covers activity recreation. `GameStore` restores the unfinished board and elapsed time after process restart. First-reveal framing animates the camera after the safe-cell wave.

## Goals / Non-Goals

- Restore an exact transform at the original viewport size and the same board location as closely as possible after resizing.
- Reuse the first-reveal tween for the Resume navigation path. Keep active camera motion in the viewport controller and durable session data in the existing store.

## Decisions

### Store the camera in board coordinates

Use a small camera snapshot containing the zoom relative to the fitted board and the normalized board point at the center of the playable area. Both point coordinates can fall outside the board when the player pans past an edge. Use the measured board geometry to convert back to the viewport's pan and zoom. Apply its existing bounds when the new layout cannot reproduce the saved view.

### Checkpoint the unfinished round's camera

Keep the latest snapshot in the session state. Checkpoint settled camera movement and capture the live view when Back returns to the start screen or the activity stops. Keep camera-only writes small so panning or pinching never reserializes the cell array on every frame. Use the current round identity to guard callbacks and reset camera data in the same save that replaces the board. Save the resting zoom if the player leaves during elastic overscroll.

### Use the opening tween for Resume

Keep the saved target available while the entrance fade is running. Wait for the board to be visible and measured, then use the shared 450 ms tween for the camera move. First-reveal framing uses that same tween after the safe-cell wave. Start centered at the usual starting zoom, or at the saved zoom if it is smaller. Skip movement when the start and target coincide, and let Android's animation scale control motion. A pan or pinch cancels the automatic move and hands control back to the player.

## Risks / Trade-offs

- Leaving during an automatic resume move could replace the saved target with a partial frame. Retain the target until restoration finishes or manual camera input interrupts it.
- The camera may have less room after a rotation. Preserve the saved board point and clamp the resulting transform using the destination viewport.
- A save may contain a readable board and missing or malformed camera data. Validate the optional camera fields independently and use the centered view when they cannot be restored.

## Migration Plan

Add optional camera data to the local session format. Older saves keep their progress and pick up a camera snapshot the next time the player moves the board or leaves the round. Older builds can still read the original board and record fields.
