# Technical Backlog (MVP Build Order)

## 1. Prioritization Model
- P0: Must-have to produce a playable build.
- P1: High-value quality and resilience.
- P2: Nice-to-have polish and optimization.

Ticket status legend:
- `TODO`
- `IN_PROGRESS`
- `DONE`
- `BLOCKED`

## 2. Milestone 1 - Project Bootstrap

### BLK-001 [P0] Initialize Android multi-module project
- Status: `TODO`
- Scope:
  - Create modules defined in architecture.
  - Configure Gradle Kotlin DSL and version catalog.
  - Verify app launches to placeholder screen.
- Acceptance criteria:
  - `./gradlew assembleDebug` passes.
  - All modules are discoverable and compile.

### BLK-002 [P0] Add static quality tooling
- Status: `TODO`
- Scope:
  - Configure ktlint + Detekt.
  - Add baseline config files.
- Acceptance criteria:
  - `./gradlew ktlintCheck detekt` passes on clean code.

### BLK-003 [P1] Setup CI pipeline
- Status: `TODO`
- Scope:
  - Build and unit test jobs on pull requests.
  - Lint/static checks.
- Acceptance criteria:
  - CI runs on every PR and blocks failing checks.

## 3. Milestone 2 - Domain Engine (Playable Core)

### BLK-010 [P0] Implement core domain models
- Status: `TODO`
- Scope:
  - Board, Cell, PieceShape, Tray, GameState, SessionStats.
- Acceptance criteria:
  - Model immutability enforced.
  - No Android imports in `core:domain`.

### BLK-011 [P0] Implement placement validator
- Status: `TODO`
- Scope:
  - Bounds and occupancy checks for shape offsets.
- Acceptance criteria:
  - Unit tests cover valid/invalid placements per shape families.

### BLK-012 [P0] Implement clear detector and resolver
- Status: `TODO`
- Scope:
  - Detect full rows, columns, 3x3 regions.
  - Resolve simultaneous clears in one step.
- Acceptance criteria:
  - Tests include multi-clear edge cases.

### BLK-013 [P0] Implement score and streak calculator
- Status: `TODO`
- Scope:
  - Base placement score.
  - Clear bonuses and streak multiplier hooks.
- Acceptance criteria:
  - Numeric behavior configurable and tested.

### BLK-014 [P0] Implement game-over checker
- Status: `TODO`
- Scope:
  - Exhaustive legal-placement scan for current tray.
- Acceptance criteria:
  - Correctly identifies dead vs. playable states across fixtures.

### BLK-015 [P0] Implement game turn orchestrator
- Status: `TODO`
- Scope:
  - End-to-end turn: place -> clear -> score -> refresh tray -> game-over check.
- Acceptance criteria:
  - One integration test covers full turn pipeline.

## 4. Milestone 3 - Piece Catalog + Generator

### BLK-020 [P0] Implement piece catalog loader
- Status: `TODO`
- Scope:
  - Parse shape definitions and weights.
  - Validate uniqueness/normalization.
- Acceptance criteria:
  - Invalid catalog fails fast with meaningful errors.

### BLK-021 [P0] Implement weighted piece generator
- Status: `TODO`
- Scope:
  - Sample pieces by weight.
  - Build tray of 3 pieces.
- Acceptance criteria:
  - Statistical sampling tests pass tolerance thresholds.

### BLK-022 [P1] Add fairness guard and dead-tray retries
- Status: `TODO`
- Scope:
  - Recent history down-weighting.
  - Retry logic for placeable tray when possible.
- Acceptance criteria:
  - Repeat frequency reduced against baseline in simulation test.

## 5. Milestone 4 - Data and Persistence

### BLK-030 [P0] Implement Proto DataStore schemas
- Status: `TODO`
- Scope:
  - Snapshot schema for game state.
  - Settings schema for toggles.
- Acceptance criteria:
  - Schema includes version field for migrations.

### BLK-031 [P0] Implement repositories
- Status: `TODO`
- Scope:
  - GameRepository, StatsRepository, SettingsRepository implementations.
- Acceptance criteria:
  - Save/load round-trip tests pass.

### BLK-032 [P1] Implement snapshot migration strategy
- Status: `TODO`
- Scope:
  - Handle future schema changes safely.
- Acceptance criteria:
  - Migration tests from v1 fixture to current version pass.

## 6. Milestone 5 - Gameplay UI (Compose)

### BLK-040 [P0] Implement GameViewModel intents and state
- Status: `TODO`
- Scope:
  - Intents for drag/drop, pause/resume, restart.
  - StateFlow-based UI state.
- Acceptance criteria:
  - ViewModel tests verify state transitions.

### BLK-041 [P0] Build board rendering and tray rendering
- Status: `TODO`
- Scope:
  - 9x9 board with region delineation.
  - 3-slot tray.
- Acceptance criteria:
  - Board, tray, score always visible.

### BLK-042 [P0] Implement drag/drop interaction
- Status: `TODO`
- Scope:
  - Drag preview with valid/invalid highlight.
  - Drop handling into engine.
- Acceptance criteria:
  - Invalid drop never mutates board.

### BLK-043 [P1] Add clear and combo animations
- Status: `TODO`
- Scope:
  - Clear highlight effect.
  - Combo text feedback.
- Acceptance criteria:
  - Animations do not introduce noticeable input lag.

### BLK-044 [P1] Implement pause and game-over UI
- Status: `TODO`
- Scope:
  - Pause overlay.
  - Game-over dialog with score and stats.
- Acceptance criteria:
  - Restart and return-home actions work.

## 7. Milestone 6 - Audio, Haptics, Settings

### BLK-050 [P1] Implement feedback manager
- Status: `TODO`
- Scope:
  - Sound/haptic mapping for domain events.
- Acceptance criteria:
  - Place, clear, invalid, game-over cues trigger correctly.

### BLK-051 [P1] Implement settings screen toggles
- Status: `TODO`
- Scope:
  - Sound enable/disable.
  - Haptics enable/disable.
- Acceptance criteria:
  - Toggle values persist across restarts.

## 8. Milestone 7 - QA, Performance, Release Readiness

### BLK-060 [P0] Add domain test suite completion gate
- Status: `TODO`
- Scope:
  - Achieve comprehensive tests for rules engine.
- Acceptance criteria:
  - Required scenarios from REQUIREMENTS pass.

### BLK-061 [P1] Add UI smoke tests
- Status: `TODO`
- Scope:
  - Start game, place piece, trigger game-over flow.
- Acceptance criteria:
  - Instrumented tests stable on CI emulator.

### BLK-062 [P1] Add macrobenchmark and baseline profiles
- Status: `TODO`
- Scope:
  - Startup and frame timing benchmarks.
- Acceptance criteria:
  - Measured performance meets MVP targets.

### BLK-063 [P0] Release checklist and hardening
- Status: `TODO`
- Scope:
  - Crash checks for lifecycle transitions.
  - Data safety declaration inputs.
  - Proguard/R8 release sanity check.
- Acceptance criteria:
  - Release candidate passes manual checklist and CI.

## 9. Cross-Cutting Tasks

### BLK-070 [P1] Accessibility pass
- Status: `TODO`
- Scope:
  - Content descriptions, contrast checks, scalable text handling.
- Acceptance criteria:
  - Core game actions are accessible with TalkBack labels.

### BLK-071 [P2] Localization readiness pass
- Status: `TODO`
- Scope:
  - String externalization and locale-safe formatting.
- Acceptance criteria:
  - No hardcoded UI strings in Kotlin source.

### BLK-072 [P2] Optional analytics abstraction
- Status: `TODO`
- Scope:
  - Non-PII event logger abstraction and no-op implementation.
- Acceptance criteria:
  - Runtime toggle controls analytics emission.

## 10. First Sprint Candidate (Recommended)
Include first sprint:
1. BLK-001
2. BLK-002
3. BLK-010
4. BLK-011
5. BLK-012
6. BLK-015

## 11. Implemented Change Requests (Post-MVP Iteration)

### BLK-090 [P1] Drag preview highlight on board
- Status: `DONE`
- Delivered:
  - Live board overlay while dragging.
  - Valid/invalid preview colors for prospective drop footprint.
  - Preview-time highlight of rows, columns, and 3x3 regions that would clear on drop using a distinct color.

### BLK-091 [P1] Clear event visual animation
- Status: `DONE`
- Delivered:
  - Clear-transition feedback using highlight, scale pulse, and fade.

### BLK-092 [P1] Responsive board + top inset fix
- Status: `DONE`
- Delivered:
  - Full-width responsive board sizing with symmetric margins.
  - Status-bar safe layout to prevent top clipping.
  - Subtle alternating 3x3-block background shades for board readability without heavy separators.
  - Centered tray row with width-aware slot sizing.
  - Tray piece scaling based on tray slot size with chunk size fixed across all turns and brick combinations.

### BLK-093 [P1] Drag UX alignment and sizing
- Status: `DONE`
- Delivered:
  - Dragged piece shown at board-cell scale.
  - Dragged piece shown slightly above finger for better placement visibility.
  - Balanced nearest-cell snapping for drop anchor (reduced upper-left bias).
  - Whole-slot drag gesture handling so drag can start anywhere inside tray slot.
  - Unplaceable tray pieces are disabled (non-draggable/non-tappable) and greyed out for visual clarity.
  - Pause button removed from active gameplay controls.
  - Restart moved into top-right overflow (burger) menu (without title text in bar).
  - Top bar updated to full-width, square-corner styling.
  - Top bar color aligned with placed-brick color.
  - Top bar receives status-bar inset handling to avoid overlap with system indicators.

### BLK-094 [P2] Custom launcher branding icon
- Status: `DONE`
- Delivered:
  - Adaptive launcher icon resources and manifest wiring.
  - Original L-shaped brick motif replacing default Android icon.

Sprint success criteria:
- You can place predefined pieces on a test board in unit/integration tests.
- Clear detection works for rows/columns/regions.
- Project compiles cleanly with quality gates enabled.
