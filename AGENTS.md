# Repository Guidelines

## Project Structure

The Android app lives in the `app` module. Kotlin sources are under `app/src/main/java/com/example/minesweeper/`. Put board generation, flood fill, and win conditions in `game/`. Keep this package independent of Android so its tests can run on the JVM.

`GameViewModel.kt` handles player actions and exposes state to the Compose screen in `ui/`. `data/GameStore.kt` persists the board and records. Android resources, including icons and themes, live in `app/src/main/res/`. Unit tests mirror the game package under `app/src/test/java/`. The demo notes, screenshot, and device test results are in `docs/`.

## Build, Test, and Run

Open the directory containing `settings.gradle.kts` in Android Studio. Install SDK Platform 37 and select an emulator or phone running API 26 or higher. Select the `app` run configuration and press **Run** to launch the game.

Run the Gradle wrapper from the project root. On macOS or Linux, use `./gradlew` in place of `.\gradlew.bat`.

| Windows command | Purpose |
| --- | --- |
| `.\gradlew.bat :app:assembleDebug` | Build `app/build/outputs/apk/debug/app-debug.apk`. |
| `.\gradlew.bat :app:testDebugUnitTest` | Run the JUnit 4 suite locally. |
| `.\gradlew.bat :app:lintDebug` | Check Android code and resources with Android Lint. |

After a successful debug build for an app change, install the APK on the owner's phone if ADB can positively identify it. Check both active ADB servers if the phone is missing from the default list. Target the physical phone explicitly and use `adb install -r` to preserve saved data. Skip installation if the phone is unavailable or the owner asks to skip it.

## Coding Style

Follow the official Kotlin style configured in `gradle.properties`. Use four spaces per indentation level, PascalCase for classes and UI composables, and lowerCamelCase for properties and action functions. Keep player-facing text in Vietnamese.

## Testing Guidelines

Name test classes after the subject, as in `MinesweeperGameTest`, and methods after the behavior, such as `cornersAndEdgesDoNotWrapRows`. Use seeded randomness for reproducible board tests. There is no configured coverage threshold. For board layout changes, check zoom, scrolling to the last column, and long-press flagging on an emulator.

## Commits and Pull Requests

This checkout has no Git history to establish a commit convention. Use short imperative subjects such as `Increase board cell size`. In a pull request, explain the player-visible change, link any related issue, and list the checks you ran. Include a screenshot for layout changes. Keep machine-specific `local.properties` and generated `build/` and `dist/` files out of commits.
