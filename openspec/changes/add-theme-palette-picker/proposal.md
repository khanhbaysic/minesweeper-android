# Proposal

## Why

Give players a wider choice of high-contrast color combinations and a quick way to preview them. Move general settings to the start screen so the play header stays focused on the board and its status.

## What Changes

- Add Iris, Rose, Copper, Mint, Galaxy, and Seabed alongside Light, Dark, and the System option. Galaxy pairs electric pink with deep purple, and Seabed pairs neon green with deep blue. Each theme uses an accent, a background, and a near-black or near-white text color.
- Make System follow the device's Material You colors and light or dark appearance. Use the built-in light and dark palettes on older Android versions.
- Replace the top-right three-dot control with a palette button. It opens a column of two-color swatches and marks the selected theme with a thick outer ring.
- Ease the accent, background, and text colors into the selected theme together.
- Add a Settings gear beneath the new-game controls on the start screen. Language, Help, and Statistics open from Settings.
- Keep round setup in the start and replay controls. Put Zoom in, Zoom out, and Fit board in the board's accessibility actions, alongside touch pan and pinch.

## Capabilities

### Modified Capabilities

- `theme-preferences` defines the new palettes, animated chooser, contrast, and retained theme selection.
- `play-screen` defines Settings placement, header controls, and how players continue to reach round setup and board navigation.
- `language-preferences` moves language selection to Settings and describes changing languages during a pause.

## Impact

The theme catalog, appearance preference, Android bar colors, Compose header, start actions, and localized accessibility labels are affected. The palette choices and contrast calculations are recorded in [the design](design.md).
