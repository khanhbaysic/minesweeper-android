## 1. Tile drawing

- [x] 1.1 Flatten idle tile drawing and reuse tile geometry and clue styles while retaining Compose touch and accessibility behavior.

## 2. Recomposition

- [x] 2.1 Pass individual cell data into tiles and scope clock updates to the components that display time.

## 3. Reveal animation

- [x] 3.1 Share safe-cell animation timing across the board and cache mine geometry while retaining the current reveal timing and camera behavior.

## 4. Session storage

- [ ] 4.1 Encode and persist snapshots with one ordered background writer and preserve saved-game compatibility.

## 5. Game engine

- [ ] 5.1 Reduce neighbor and flood-fill allocations while preserving seeded placement, traversal order, and existing game rules.

## 6. Verification

- [ ] 6.1 Verify the final build and repeatable board interactions. Compare real-device frame timings if the phone is available and record any measurement limits.
