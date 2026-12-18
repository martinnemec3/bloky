# Project Skeleton Plan

## 1. Overview
This document defines the initial Android project structure for the Block Sudoku MVP, including modules, package layout, and first implementation classes.

## 2. Repository Layout

```text
blokudoku/
  settings.gradle.kts
  build.gradle.kts
  gradle/libs.versions.toml
  gradle.properties
  app/
  core/
    domain/
    data/
    ui/
  feature/
    game/
    settings/
    results/
  benchmark/
  docs/
```

Recommended docs location after setup:
- Move architecture/requirements/spec files into `docs/` once project scaffolding is in place.

## 3. Gradle Module List
- `:app`
- `:core:domain`
- `:core:data`
- `:core:ui`
- `:feature:game`
- `:feature:settings`
- `:feature:results`
- `:benchmark` (optional at first commit, recommended by milestone 2)

## 4. Package Naming
Base package:
- `com.martin.blokudoku`

Module package roots:
- `com.martin.blokudoku.app`
- `com.martin.blokudoku.core.domain`
- `com.martin.blokudoku.core.data`
- `com.martin.blokudoku.core.ui`
- `com.martin.blokudoku.feature.game`
- `com.martin.blokudoku.feature.settings`
- `com.martin.blokudoku.feature.results`

## 5. Module-by-Module File Skeleton

### 5.1 `:app`
Purpose:
- Application entry point, navigation host, DI graph wiring, theme setup.

Suggested structure:

```text
app/src/main/java/com/martin/blokudoku/app/
  BlokudokuApp.kt
  MainActivity.kt
  navigation/
    AppNavGraph.kt
    AppDestinations.kt
  di/
    AppModule.kt
  theme/
    Color.kt
    Type.kt
    Theme.kt
```

### 5.2 `:core:domain`
Purpose:
- Pure game engine and use-case logic. No Android framework imports.

Suggested structure:

```text
core/domain/src/main/java/com/martin/blokudoku/core/domain/
  model/
    Board.kt
    Cell.kt
    PieceShape.kt
    PieceInstance.kt
    Tray.kt
    GameState.kt
    SessionStats.kt
    GameStatus.kt
    ClearSet.kt
    PlacementAttempt.kt
    PlacementResult.kt
  engine/
    GameEngine.kt
    PlacementValidator.kt
    ClearDetector.kt
    ScoreCalculator.kt
    GameOverChecker.kt
  generator/
    PieceGenerator.kt
    PieceCatalog.kt
    RandomSource.kt
  usecase/
    StartNewGameUseCase.kt
    ApplyPlacementUseCase.kt
    ResumeGameUseCase.kt
  repository/
    GameRepository.kt
    StatsRepository.kt
    SettingsRepository.kt
```

### 5.3 `:core:data`
Purpose:
- Repository implementations, DataStore, serialization, mapping.

Suggested structure:

```text
core/data/src/main/java/com/martin/blokudoku/core/data/
  datastore/
    GameSnapshotSerializer.kt
    GameDataStoreSource.kt
    SettingsDataStoreSource.kt
  mapper/
    GameStateMapper.kt
    SettingsMapper.kt
  repository/
    GameRepositoryImpl.kt
    StatsRepositoryImpl.kt
    SettingsRepositoryImpl.kt
  proto/
    game_snapshot.proto
    settings.proto
  di/
    DataModule.kt
```

### 5.4 `:core:ui`
Purpose:
- Reusable Compose components and design tokens.

Suggested structure:

```text
core/ui/src/main/java/com/martin/blokudoku/core/ui/
  components/
    ScoreCard.kt
    BlokudokuButton.kt
    DialogScaffold.kt
  board/
    BoardCellView.kt
    BoardGridView.kt
  tray/
    TrayPieceView.kt
  feedback/
    ComboBadge.kt
  theme/
    ColorTokens.kt
    Spacing.kt
    Shapes.kt
    Typography.kt
```

### 5.5 `:feature:game`
Purpose:
- Game screen, drag/drop interaction, ViewModel, state/effects.

Suggested structure:

```text
feature/game/src/main/java/com/martin/blokudoku/feature/game/
  ui/
    GameScreen.kt
    GameTopBar.kt
    GameTray.kt
    GameDialogs.kt
  interaction/
    DragController.kt
    DropTargetMapper.kt
  vm/
    GameViewModel.kt
    GameUiState.kt
    GameIntent.kt
    GameUiEffect.kt
  mapper/
    UiStateMapper.kt
```

### 5.6 `:feature:settings`
Purpose:
- Audio/haptics toggle UI and settings state.

Suggested structure:

```text
feature/settings/src/main/java/com/martin/blokudoku/feature/settings/
  SettingsScreen.kt
  SettingsViewModel.kt
  SettingsUiState.kt
```

### 5.7 `:feature:results`
Purpose:
- Game-over presentation and summary.

Suggested structure:

```text
feature/results/src/main/java/com/martin/blokudoku/feature/results/
  ResultsScreen.kt
  ResultsViewModel.kt
  ResultsUiState.kt
```

### 5.8 `:benchmark` (optional first, required pre-release)
Purpose:
- Startup/frame benchmarks and baseline profile generation.

Suggested structure:

```text
benchmark/src/main/java/com/martin/blokudoku/benchmark/
  StartupBenchmark.kt
  FrameTimingBenchmark.kt
  BaselineProfileGenerator.kt
```

## 6. Resource Structure (Per Module Where Relevant)

```text
src/main/res/
  values/
    strings.xml
    colors.xml
    dimens.xml
  values-night/ (optional)
  drawable/
  font/
  raw/ (sound effects)
```

Guidelines:
- Keep all user-facing strings in resources from day one.
- Keep gameplay config (scoring and generation weights) outside hardcoded UI.

## 7. Dependency Injection Boundaries (Hilt)
- `:app` contains app-level bindings and feature entry points.
- `:core:data` provides repository implementations.
- `:core:domain` exposes interfaces and use cases.
- Feature modules inject use cases, never concrete data classes directly.

## 8. Initial Navigation Graph
Routes:
- `game` (start destination)
- `settings`
- `results` (or dialog route controlled by game state)

MVP simplification:
- `results` can be an in-screen dialog from `game` to reduce navigation complexity.

## 9. Build Variants and Environments
Build types:
- `debug`
- `release`

Optional flavor dimensions (if needed later):
- `env`: `dev`, `prod`

Use cases:
- Enable verbose logging and debug overlays only in `debug`.
- Keep analytics disabled by default in non-prod builds.

## 10. Setup Order (Implementation Sequence)
1. Bootstrap Gradle project + module graph.
2. Implement `:core:domain` models and engine with tests.
3. Implement `:core:data` persistence and repository adapters.
4. Build `feature:game` ViewModel and basic screen rendering.
5. Add drag/drop interaction and clear animations.
6. Add settings and results flows.
7. Add UI tests + benchmark module.
8. Add CI workflow and release checks.

## 11. Definition of Done for Skeleton
- All modules compile.
- App launches into `GameScreen` with mock state.
- Domain tests run green in CI.
- DataStore loads/saves minimal `GameState`.
- Navigation between game and settings works.
