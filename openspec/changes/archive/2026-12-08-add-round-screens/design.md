# Design

## Context

`MinesweeperApp` currently composes the board on launch and shows a result dialog from `GameStatus`. `GameViewModel` gates timing on the activity lifecycle and uses `GameStore` to save the board and aggregate records in a single preference edit. The engine already records the actual mine index for direct hits and opens triggered by a numbered clue.

## Goals and scope

Give the round lifecycle distinct screen states while reusing the current board viewport, engine, settings, and aggregate records. Keep timing, history, and the result animation independent so a round finishes even if the animation is interrupted.

## Decisions

### Navigation and timing

Use Home and Board as top-level destinations. The Board destination shows play, win results, or the loss review according to the round status. Keep the top-left arrow in the common Board header above the result content. Android Back dismisses an open menu or confirmation first and returns to Home from the board. This keeps navigation available while the win panel is open or a mine wave is in progress.

Keep the destination in the ViewModel across activity recreation and initialize it to Home on a new launch. Add a pause transition that updates elapsed time before stopping the ticker and saving the round. Keep the viewport and flag mode when returning Home within the same live session. Keep the chosen next difficulty separate from the board's difficulty so Resume can return to the original round. Preserve the existing confirmation before replacing an in-progress round.

### Screen layout and difficulty motion

Use the app's existing launcher artwork on Home. Group its selector and primary action below the icon, with Resume available when there is progress. Keep the three-dot menu for appearance, language, help, and statistics. Place a bounded, scrollable history panel next to or below the won board according to the available width. Keep Close under the rows and the Back arrow in the fixed header. Closing the panel reveals the same next-round controls used on a loss, while the completed board remains in place.

Build one reusable selector with 48 dp arrow targets and a clipped, stable center lane. Use Compose `AnimatedContent` with the difficulty index to choose the slide direction and keep tap targets stationary during rapid navigation. Respect the system animation setting. Use localized resources for screen text, selected state, dates, and accessibility labels.

### Result data and persistence

Add a small match summary containing difficulty, outcome, completion timestamp, and elapsed seconds. Prepend it when an unfinished round becomes won or lost, cap each difficulty at five, and write the updated history in the same preference edit as the finished board and aggregate records. Insertion order provides a stable newest-first view when multiple matches finish in the same second or the clock changes. Keep the existing aggregate record keys and read malformed history separately from the board snapshot.

### Mine wave and color

Drive the loss reveal with one animation per newly lost round. Compute the squared Euclidean distance from the recorded detonation to each mine using grid rows and columns, then compare it with the squared animated radius. Render the immediate red origin separately and draw any wave accent on the existing board layer so it follows pan and zoom. Bring an offscreen detonation into view at the current scale when needed. Update both visual and accessible mine states at the same reveal threshold. Show the complete lost board when motion is disabled or when restoring a finished review after an interruption.

Use vivid cobalt for the Material primary, covered tiles, and the launcher artwork accents, with lighter blue values for dark mode and accessible foreground colors. Keep the semantic red detonation, distinct flag and wrong-flag treatments, and coordinated XML window colors. Verify clues and normal text against their actual surfaces in both appearances.

## Risks and trade-offs

- A large win panel can crowd the board on a short display. Keep the results region scrollable, use adjacent placement in wide layouts, and pin its Close action alongside the shared navigation.
- The Home pause transition and the activity lifecycle both affect timing. Use a single ticker gated by both conditions and verify navigation, backgrounding, and interruptions around a win or loss.
- A wave can be interrupted by Back, a configuration change, or reduced motion. Tie the animation to round identity and keep persisted loss and history independent of animation completion.

## Migration plan

Read existing saves and aggregate records as before. An absent history field starts with an empty list, and finished boards saved by previous builds do not create retrospective records. Keep the prior theme and language settings. Merge the completed OpenSpec changes `add-light-dark-themes` and `redesign-game-ui` in that order before archiving this delta.
