## Context

Extreme has 600 cells. The board camera already updates a shared graphics layer. Tile drawing, recomposition, reveal scheduling, and move-time work can be measured and changed independently.

## Decisions

1. Draw each idle tile without a separate rounded clip and press layer. Keep Compose hit targets and semantics. Apply the press transform during drawing only on the affected tile.
2. Pass individual cell data to tiles and collect the timer in the header. Preserve the game snapshot as the source of truth for moves and recovery.
3. Schedule safe-cell animation on a shared board clock with independent arrival times for overlapping moves. Retain the existing mine-wave clock and cache mine geometry.
4. Send immutable save snapshots to one ordered background writer. Keep the existing preference keys and JSON format so older builds and saved rounds remain compatible.
5. Reduce temporary collections in mine placement and flood fill. Retain the engine's randomized mine placement, safe first neighborhood, and chord order.

## Verification and rollback

Verify each stage before committing it. Check the full Extreme board, gestures, first-reveal zoom, and resume in the emulator. Compare full-board and zoomed-in frame timing on a real 120 Hz device when available. Use the resulting timing and trace to decide whether a Canvas rewrite is warranted. The pre-change commit and stage commits provide rollback points.

The debug build, 31 unit tests, and lint passed. MuMu checks covered full-board panning and zoom, long-press flagging, opening zoom and its interruption by a drag, ordered save recovery on a legacy board, and progressive mine reveals on Hard and Extreme. The full-board emulator timing samples were inconclusive. The baseline sample reported a 6 ms median and an 8 ms 95th percentile, while the optimized sample reported a 5 ms median and a 17 ms 95th percentile. The zoomed-in samples both reported 5 ms at the median and 95th percentile. The phone was disconnected and the 120 Hz behavior still needs device measurement.
