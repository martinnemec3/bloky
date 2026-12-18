# Bloky - Architecture

## 1. Architecture Goals
- Deliver a stable Android MVP for endless single-player gameplay.
- Keep core game logic deterministic and independent of UI framework.
- Make scoring, piece generation, and balance tunable without touching game engine code.
- Support fast iteration (testing, profiling, telemetry toggles) and future feature growth.

## 2. Technology Stack and Tooling

### 2.1 Platform and Language
- Android minSdk: 26 (Android 8.0)
- targetSdk: latest stable at implementation time
- Language: Kotlin
- UI toolkit: Jetpack Compose (Material 3)

### 2.2 Build and Dependency Management
- Build system: Gradle Kotlin DSL
- Version catalog: `gradle/libs.versions.toml`
- Dependency injection: Hilt
- Serialization: Kotlinx Serialization
- Async/concurrency: Kotlin Coroutines + Flow

### 2.3 Storage and Preferences
- Local persistence:
  - Proto DataStore for in-progress game snapshot and settings
  - Room for historical stats (optional in MVP, enabled if leaderboard/history screen is added)

### 2.4 Quality and Developer Tooling
- Static analysis: Detekt + ktlint
- Unit tests: JUnit5 + Truth
- Coroutine testing: kotlinx-coroutines-test
- UI tests: Compose UI Test + Espresso (minimal bridging)
- Snapshot/baseline checks: Paparazzi or Compose screenshot tests (optional, recommended)
- Benchmarking: Macrobenchmark + Baseline Profiles

### 2.5 CI/CD
- CI: GitHub Actions
- Required pipeline stages:
  - Build (`assembleDebug`)
  - Unit tests
  - Lint + Detekt
  - Instrumented smoke tests on emulator (nightly or release branch)

## 3. High-Level Architecture
Use Clean Architecture with MVVM in presentation:
- `app` layer: Android entry points, navigation, app theme, DI wiring.
- `feature-game` layer: gameplay UI and ViewModel.
- `core-domain` layer: pure game engine and use cases.
- `core-data` layer: repositories, local persistence, config loading.
- `core-ui` layer: reusable Compose components and design tokens.

Primary principle: game rules live only in domain; UI only renders state and dispatches intents.

## 4. Module Layout

### 4.1 Proposed Gradle Modules
- `:app`
- `:core:domain`
- `:core:data`
- `:core:ui`
- `:feature:game`
- `:feature:settings`
- `:feature:results`
- `:benchmark` (optional but recommended)

### 4.2 Dependency Direction
- `app` -> `feature:*`, `core:*`
- `feature:*` -> `core:domain`, `core:ui`
- `core:data` -> `core:domain`
- `core:domain` has no Android dependencies

## 5. Domain Model (Core Game Engine)

### 5.1 Core Entities
- `Board`: fixed 9x9 boolean occupancy grid.
- `Cell`: row/column pair.
- `PieceShape`: immutable shape definition using relative offsets.
- `Tray`: exactly 3 current pieces.
- `GameState`:
  - board
  - tray
  - score
  - bestScore
  - streak
  - turn index
  - session stats (placed pieces, clears by type)
  - game status (`Running`, `Paused`, `GameOver`)

### 5.2 Value Objects
- `PlacementAttempt(pieceId, anchorCell)`
- `PlacementResult(valid, touchedCells, clearedLines, scoreDelta, streakAfter)`
- `ClearSet(rows, columns, regions)`

### 5.3 Determinism Rules
- All engine methods are pure: `(state, input) -> newState + events`.
- Random generation is seeded through an injected `RandomSource` interface.
- No direct wall-clock calls in engine (time is provided by caller when needed for analytics).

## 6. Game Flow and State Machine

### 6.1 Turn Pipeline
1. Player drags and drops piece.
2. Engine validates placement.
3. If invalid: no state mutation; emit `InvalidDrop` event.
4. If valid:
  - merge piece into board
  - detect full rows/columns/regions
  - clear all completed targets in one resolution step
  - compute score delta and streak changes
  - remove used piece from tray
  - if tray empty: generate next 3 pieces
5. Evaluate game-over by scanning legal placements for all tray pieces.
6. Persist resulting game snapshot asynchronously.

### 6.2 UI State Machine
- `Loading` -> `ActiveGame` -> `GameOverDialog`
- `ActiveGame` supports transient overlay states:
  - drag preview
  - clear animation
  - pause overlay

## 7. Algorithms and Implementation Decisions

### 7.1 Board Representation
Decision:
- Store board as `BooleanArray(81)` indexed by `row * 9 + col`.
Why:
- Faster and less allocation-heavy than nested lists.
- Efficient for hot-path scans and clear operations.

### 7.2 Piece Shapes
Decision:
- Define catalog in JSON (or Kotlin object for MVP), converted to immutable `PieceShape` objects at app startup.
Why:
- Enables tuning and A/B balancing without engine rewrites.

### 7.3 Placement Validation
Decision:
- Validate by iterating piece offsets and checking bounds + occupancy.
Complexity:
- O(k), where k is piece cell count (<= 5).

### 7.4 Clear Detection
Decision:
- Scan only affected rows/columns/regions touched by new placement, then resolve union of all clears.
Why:
- Avoid unnecessary full-board scans each turn.
Complexity:
- O(1) bounded by board size and max touched groups.

### 7.5 Game-Over Detection
Decision:
- For each tray piece, test all anchor cells until one legal placement exists.
- If no piece has any legal placement, set `GameOver`.
Complexity:
- O(3 * 81 * k), bounded and acceptable for 9x9 board.

### 7.6 Piece Generation Fairness
Decision:
- Weighted random with short-term repetition guard (bag/history hybrid):
  - Keep a rolling history window (for example last 8 generated pieces).
  - Down-weight recent shapes.
  - Validate tray spawn has at least one legal placement when possible.
Why:
- Better perceived fairness while keeping randomness.

## 8. Presentation Layer (Compose)

### 8.1 Screen Composition
- `GameScreen`
  - `TopBar` (top-right overflow menu, full-width)
  - `ScoreRow` (score, best, streak)
  - `BoardGrid`
  - `TrayRow`
  - transient overlays (combo text, clear effects)
  - dialogs (`Pause`, `GameOver`)

### 8.2 ViewModel Contract
- `GameUiState` (immutable state exposed as `StateFlow`)
- `GameIntent` events:
  - `StartNewGame`
  - `ResumeGame`
  - `DragStarted(pieceId)`
  - `DragMoved(anchor)`
  - `DropRequested(pieceId, anchor)`
  - `PauseTapped`
  - `RestartTapped`
- `GameUiEffect` one-shot effects:
  - play sound
  - trigger haptic
  - show toast/snackbar

### 8.3 Rendering Performance Decisions
- Keep board cells stable-keyed to avoid broad recomposition.
- Derive drag preview state with `derivedStateOf`.
- Use `remember` and immutable models to minimize recomposition churn.
- Animate only changed cells for clear events.

### 8.4 Interaction and Layout Details (Implemented)
- Dragged piece rendering:
  - Tray pieces render in compact tray size.
  - Active dragged piece renders at board-cell size to match final placement footprint.
- Drag anchor behavior:
  - On drag start, touch position is captured and used to place the floating piece near the finger with a fixed upward lift offset for better target visibility.
  - Overlay coordinates are normalized to the same root space as the gameplay container to avoid top/bottom offset drift.
- Tray drag hit area:
  - Drag gestures are captured at tray-slot level so users can start dragging from anywhere within the slot bounds.
  - Each tray piece is checked for current legal placeability against board state.
  - Unplaceable tray pieces are non-interactive (no tap/drag) and rendered in a disabled grey style.
- Top-right control menu:
  - Pause button is removed from active gameplay controls.
  - Restart action is exposed through an overflow (burger) menu in the top-right area.
  - Top bar uses the same color as placed board bricks for visual consistency.
  - Top bar stretches edge-to-edge with square corners (no rounding).
  - Status-bar inset is applied to the top bar itself so controls do not overlap system icons.
- Drop preview and snap policy:
  - Preview is computed continuously from floating piece top-left against board bounds.
  - Valid previews are highlighted in green; invalid previews are highlighted in red.
  - Candidate clear groups (row/column/3x3 region) are highlighted with a distinct third color while previewing valid drops.
  - Anchor snapping uses nearest-cell rounding (midpoint threshold), not floor snapping, to avoid upper-left bias on tiny overlaps.
- Responsive board layout:
  - Board cell size is derived from available width (`BoxWithConstraints`) for full-width 9x9 fit with symmetric margins.
  - Gameplay container applies status-bar insets so top content is not clipped.
- Responsive tray layout:
  - Tray slot width/height is derived from available width and centered horizontally.
  - Tray piece cell size/gap are computed from slot dimensions using a fixed reference footprint so chunk size stays constant across different tray combinations.
- Board readability cue:
  - Empty board cells use subtle alternating 3x3 block background shades (blocks 1/3/5/7/9 vs 2/4/6/8) instead of strong separator lines.

### 8.5 Clear Animation Pipeline (Implemented)
- On each state update, cells transitioning from filled to empty are tracked as clear events.
- A per-cell transient animation runs for clear events:
  - color flash/highlight
  - scale pulse
  - fade out
- Animation state is ephemeral and removed after completion to keep board state source-of-truth in domain/UI state.

## 9. Persistence Architecture

### 9.1 Repository Interfaces
- `GameRepository`
  - `loadCurrentGame(): GameState?`
  - `saveCurrentGame(state: GameState)`
  - `clearCurrentGame()`
- `StatsRepository`
  - `readBestScore(): Int`
  - `writeBestScore(value: Int)`
  - `recordSession(stats)`

### 9.2 Storage Format
- Serialize game snapshot as protobuf in Proto DataStore:
  - board occupancy bitset/array
  - tray piece ids
  - score/streak/session stats
  - version field for schema migrations

### 9.3 Lifecycle Guarantees
- Save after every valid turn and on app background event.
- Restore snapshot on launch before creating a new game.
- Apply migration strategy for schema version changes.

## 10. Audio, Haptics, and Settings
- `FeedbackManager` abstraction with platform implementation.
- Map domain events (`Placed`, `Cleared`, `InvalidDrop`, `GameOver`) to sound/haptic cues.
- User settings persisted in DataStore:
  - `soundEnabled`
  - `hapticsEnabled`

## 11. Analytics and Telemetry (Optional)
- `AnalyticsLogger` interface in domain boundary, implementation in app layer.
- Track only non-PII events:
  - game start/end
  - session duration
  - final score
  - max streak
  - clear counts by type
- Guard with runtime toggle and build-type switch.

## 12. Error Handling and Resilience
- Domain returns typed failures for invalid operations; UI never crashes on invalid drop.
- Repository operations wrapped with `Result` and fallback defaults.
- Corrupt snapshot handling:
  - log error
  - reset to fresh game
  - preserve best score when possible

## 13. Testing Strategy

### 13.1 Unit Tests (Highest Priority)
- Placement validity matrix for all shape types.
- Clear detection cases:
  - single row/column/region
  - simultaneous multi-clear combinations
- Scoring/streak behavior across consecutive turns.
- Game-over detection edge cases.
- Piece generation fairness constraints and placeability checks.

### 13.2 Integration Tests
- ViewModel intent -> state transitions.
- Repository persistence round-trip and migration tests.

### 13.3 UI Tests
- Drag/drop happy path.
- Invalid drop behavior.
- Game-over dialog actions.
- State restoration after activity recreation.

## 14. Branding and Launcher Assets (Implemented)
- App icon is configured through adaptive launcher resources:
  - `@mipmap/ic_launcher`
  - `@mipmap/ic_launcher_round`
- Foreground icon uses original in-house vector art representing an L-shaped 3-cell brick motif.
- Asset files are split into:
  - background drawable
  - foreground vector drawable
  - adaptive icon wrappers in `mipmap-anydpi-v26`
- Manifest wires launcher assets through `android:icon` and `android:roundIcon` on `<application>`.

## 15. Performance Plan
- Use Macrobenchmark for startup and frame timing.
- Add Baseline Profiles for key startup/gameplay code paths.
- Add trace sections around:
  - placement validation
  - clear resolution
  - game-over scan
- Performance acceptance targets:
  - maintain smooth interaction around 60 FPS on target devices
  - cold start under requirement threshold from REQUIREMENTS.md

## 16. Security and Privacy
- No personal account data in MVP.
- All stored data local-only by default.
- If analytics enabled, avoid device identifiers and follow Google Play Data Safety policies.

## 17. Implementation Decisions Summary
1. Native Android with Kotlin + Compose, not a cross-platform engine.
2. Clean architecture with pure domain engine for deterministic testing.
3. Proto DataStore for snapshot persistence; Room optional for future history.
4. Hilt for DI and testability.
5. Weighted random + repetition guard for piece fairness.
6. Full CI gates on build, lint, and tests before release.

## 18. Open Decisions Before Coding Starts
- Exact numeric scoring and combo multipliers.
- Final shape catalog and generation weights.
- Whether to include ads/monetization hooks in MVP codebase (disabled by default).
- Minimum device performance benchmark set (specific reference models).
- Whether tablet-specific layouts are included in MVP or post-MVP.
