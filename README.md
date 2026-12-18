<h1><img src="docs/assets/bloky-icon.svg" alt="" width="48" height="48" /> Bloky</h1>

An Android single-player block puzzle. Place fixed-orientation pieces on a 9×9 board, clear complete rows, columns, or 3×3 regions, and keep playing as long as possible.

## Tech and modules

Built with Kotlin, Jetpack Compose, and Gradle Kotlin DSL. The project is split into:

- `app` — Android app entry point and gameplay screen
- `core:domain` — game rules and domain models
- `core:data` — persistence and data sources
- `core:ui` — shared UI components
- `feature:game`, `feature:settings`, `feature:results` — feature modules

## Build and test

Requires Android SDK and Java 17. Build the debug app with:

```sh
./gradlew :app:assembleDebug
```

Run JVM tests with `./gradlew test`. With an emulator or Android device connected, install the app using:

```sh
./gradlew :app:installDebug
```

Then open **Bloky** from the device launcher.

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Project docs

See [REQUIREMENTS.md](REQUIREMENTS.md) for gameplay and UX requirements, [ARCHITECTURE.md](ARCHITECTURE.md) for design details, and [TECHNICAL_BACKLOG.md](TECHNICAL_BACKLOG.md) for implementation status.
