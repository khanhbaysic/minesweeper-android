# Design

## Context

See proposal.md for the feature motivation. The app currently sets a light Material 3 scheme inside MinesweeperApp, with additional fixed colors in the header, footer, cells, and clue numbers. MainActivity also configures light system bar icons independently of Compose.

GameViewModel owns GameUiState and the timer. GameStore saves snapshots and records through SharedPreferences edits that update named keys. The engine is pure Kotlin. Existing JUnit tests cover the engine, and docs/KIEM_THU.md describes device checks.

## Goals / Non-Goals

**Goals**

- Give one saved appearance choice ownership across Compose and window styling.
- Make the palettes explicit and reviewable, including every clue and cell state.
- Make theme selection independent of round transitions.

**Non-Goals**

Automatic system-follow mode, wallpaper-derived palettes, and custom color editing are outside this proposed two-mode chooser.

## Decisions

### Use an explicit ThemeMode and a dedicated preference key

Add LIGHT and DARK values and load a theme_mode string through GameStore before constructing the initial GameUiState. Missing, unrecognized, or incorrectly typed values resolve to LIGHT. Save this key immediately on selection using the existing preference store.

Expose a ViewModel action that copies only the selected theme into the current UI state and writes only the preference key. Round saves continue updating their existing keys. New rounds copy the existing theme, and loading the theme succeeds independently of loading the board snapshot.

An independent preference key fits the existing small local store and supports installations created before this feature. Embedding the choice in the board JSON would couple settings recovery to round recovery. A separate DataStore would add storage infrastructure for a single setting.

### Centralize Material and board color roles

Add ui/theme/ with MinesweeperTheme and a small board palette. Use MaterialTheme.colorScheme for standard components and explicit board roles for covered cells, opened cells, flags, mines, explosions, incorrect flags, outlines, highlights, and clue colors 1–8.

Light mode uses the current warm light background and green identity. Dark mode uses charcoal surfaces, lighter green accents, brighter clue colors, and amber flags. Each number is still rendered as text. Incorrect flags retain their cross marker and the detonated mine retains its dedicated highlight.

Review every color literal in MinesweeperApp, including icon highlights, cell bevels, metrics, dialogs, and disabled controls. A Material scheme switch alone would leave these custom elements fixed. Centralized roles also make palette contrast checks possible without launching a round.

### Add a header chooser with immediate selection

Place a 48 dp sun/moon action beside the existing title and difficulty control. Provide the description “Đổi giao diện”. Open an AlertDialog titled “Giao diện” with selectable radio rows for “Sáng” and “Tối”. Mark the current selection, apply a tapped option, and close the dialog. Back or outside dismissal retains the current mode.

A chooser makes both available modes and the current selection explicit. A direct toggle would provide fewer selection cues. Check header fit on narrow displays and with enlarged text.

### Recompose the active screen and synchronize system bars

Keep the existing stateful screen at the same composition location when the theme changes. Avoid using the theme as a key for the board or screen. This retains rememberSaveable zoom, scroll state, and result-dialog dismissal state.

MainActivity observes the selected mode and updates enableEdgeToEdge/SystemBarStyle in an effect keyed to that mode. Use the existing Activity APIs for platform-specific icon support and fallback scrims. Verify the first Compose frame uses the saved mode and the resulting status/navigation bars have legible icons.

Forcing Activity recreation on each selection would complicate preserving transient play settings. Theme selection should leave the foreground timer running normally.

## Risks / Trade-offs

- Fixed custom colors could survive the refactor → audit each screen, dialog, clue, and finished-board state in both modes.
- Clue colors can lose contrast on dark cells → check all eight clues and target a text contrast ratio of at least 4.5 against the opened-cell background.
- A setting write could overwrite session data → use a dedicated key and verify board JSON and records before and after selection.
- Window appearance differs across Android versions → test gesture navigation on the current emulator and three-button navigation on API 26 when available.
- Native startup window styling is separate from the first Compose frame → inspect cold launch for distracting flashes and keep launch resources compatible with the runtime palette.

## Migration Plan

Introduce the optional preference key with LIGHT as its fallback. Existing board snapshots remain readable. Exercise an upgrade using an installation with a saved round and no theme key. Rolling back the feature leaves an extra preference key that older builds ignore.
