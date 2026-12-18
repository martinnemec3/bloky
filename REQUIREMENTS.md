# Bloky - Requirements

## 1. Purpose
Define the functional and behavioral requirements for an Android puzzle game inspired by block-placement + sudoku-style clearing mechanics.

## 2. Product Scope
- Platform: Android (phone first, tablet compatible).
- Genre: Single-player puzzle.
- Core loop: Drag blocks from a tray to a board, complete lines/regions, earn score, survive as long as possible.
- Initial release target: MVP with one endless mode.

## 3. Core Game Rules

### 3.1 Board
- The board MUST be a 9x9 grid.
- The board MUST visually indicate 3x3 regions.
- Each cell MUST have one of two states: empty or filled.

### 3.2 Pieces
- Pieces MUST be polyomino-style blocks made of 1 to 5 unit cells.
- A tray MUST always display exactly 3 available pieces.
- Piece rotation MUST be disabled in MVP (pieces are fixed orientation).
- Once all 3 tray pieces are placed, the tray MUST refresh with 3 new random pieces.

### 3.3 Placement
- Player MUST place pieces by drag-and-drop from tray to board.
- A placement is valid only if:
  - Every unit cell of the piece maps to an in-bounds board cell.
  - All target board cells are empty.
- On valid drop, the piece MUST lock immediately into the board.
- On invalid drop, the piece MUST return to tray without changing board state.

### 3.4 Clearing
- After each successful placement, the game MUST evaluate clears.
- A clear MUST occur for any fully filled:
  - Horizontal row (9 cells)
  - Vertical column (9 cells)
  - 3x3 region (9 cells)
- If multiple lines/regions complete at once, all MUST clear in the same resolution step.
- Clear resolution MUST happen before checking game-over.
- Clearing MUST set affected cells back to empty.

### 3.5 Game Over
- Game over MUST trigger when none of the 3 current tray pieces can be legally placed anywhere on the board.
- Game over MUST be evaluated after placement and clear resolution.
- On game over, the app MUST present:
  - Final score
  - Session stats (at least: total blocks placed, total clears)
  - Actions: restart, return to home

## 4. Scoring and Combo Behavior

### 4.1 Base Scoring
- Score MUST increase for each placed piece.
- Score MUST additionally increase for each cleared row/column/region.

### 4.2 Combo / Streak
- A streak counter SHOULD increase when consecutive turns include at least one clear.
- A turn without clear SHOULD reset streak to 0.
- Score bonus SHOULD scale with streak value.
- Exact numeric values MAY be tuned from configuration without code changes.

### 4.3 Feedback
- Score changes MUST be visible immediately after placement/clear.
- Combo/streak feedback SHOULD be shown with lightweight animation and text.

## 5. Piece Generation Requirements
- Generator MUST produce only predefined, valid piece shapes from a shape catalog.
- Generator MUST avoid impossible trays where all 3 pieces are currently unplaceable at spawn time, unless board is genuinely near-dead and no valid tray exists.
- Randomness MUST feel fair over long sessions (no heavy short-term repetition of identical shapes).
- Generation logic SHOULD support weighted probabilities via configuration.

## 6. UX / Interaction Requirements

### 6.1 Input and Controls
- Touch interactions MUST support:
  - Pick up piece
  - Drag piece
  - Drop piece
- During drag, the floating piece MUST be rendered at board-cell scale (same footprint as final placement on board).
- During drag, the floating piece SHOULD be rendered slightly above the finger to keep target cells visible.
- Drag start tolerance MUST allow starting drag from anywhere inside the piece tray slot (not only directly on painted piece cells).
- Tray pieces that currently have no legal placement on the board MUST be disabled (not draggable and not tappable).
- Drag preview MUST show:
  - Piece footprint
  - Valid/invalid placement state
- Drag preview MUST additionally highlight any row, column, or 3x3 block that would clear if the piece is dropped in the current preview position.
- The clear-target highlight MUST use a distinct color from the placement-valid/invalid colors.
- Preview anchor snapping SHOULD switch at approximately cell midpoints (nearest-cell behavior), not on first-pixel overlap into adjacent cells.
- Controls MUST remain responsive at 60 FPS target on mid-range devices.

### 6.2 Visual Behavior
- Board, tray, and score MUST always be visible during gameplay.
- Clear events MUST include visual feedback (highlight + clear animation).
- Invalid drop SHOULD include subtle haptic and/or visual rejection feedback.
- Gameplay layout MUST respect system bars so top content is not clipped.
- The gameplay top bar (with overflow/burger menu) MUST be full-width and MUST not overlap Android system status indicators.
- The gameplay top bar SHOULD use the same color family as placed board bricks.
- The gameplay top bar MUST use square corners (no rounded corners).
- Board SHOULD fit available width with symmetric horizontal margins on phone screens.
- Empty board cells SHOULD use subtle alternating 3x3 block background shades (for example blocks 1/3/5/7/9 slightly different from 2/4/6/8) to improve readability without heavy separators.
- Tray SHOULD be horizontally centered and use available width efficiently.
- Tray piece rendering SHOULD scale proportionally with tray slot size so tray remains readable across screen sizes.
- Tray chunk size MUST remain constant across turns and across any brick combination (no per-combination resizing).
- Disabled tray pieces MUST be visually distinct (for example greyed out) so players can recognize they are currently unusable.

### 6.3 Session Flow
- App MUST support:
  - New game
  - Restart from game-over dialog
- During active gameplay, restart action SHOULD be available in a top-right overflow (burger) menu.
- If app goes to background, current game state MUST be preserved and restored.

## 7. Data and Persistence
- The game MUST persist:
  - Current in-progress board state
  - Current tray pieces
  - Current score
  - Best score
- Persistence MUST survive app restart and device reboot.
- Clearing app data MAY reset progress and best score.

## 8. Audio and Haptics
- MVP SHOULD include:
  - Placement sound
  - Clear sound
  - Game-over sound
- MVP SHOULD include optional haptic feedback for place/clear/invalid drop.
- Audio/haptics MUST be toggleable in settings.

## 9. Performance and Stability
- Cold start time SHOULD be under 2.5 seconds on representative mid-range Android hardware.
- During gameplay, frame drops SHOULD be minimal and not impact input accuracy.
- App MUST not crash on common lifecycle events (rotate if supported, background/foreground, low-memory reclaim).

## 10. Accessibility and Localization
- UI text MUST support Android dynamic font scaling (within layout constraints).
- Core actions (restart, pause, settings) MUST have accessible labels.
- Colors for valid/invalid placement SHOULD be distinguishable beyond hue alone.
- MVP MAY ship with English only; architecture SHOULD be localization-ready.

## 11. Telemetry (Optional for MVP)
- If analytics is enabled, app SHOULD track:
  - Session length
  - Final score
  - Highest streak
  - Number of clears by type (row/column/region)
- Telemetry MUST avoid personal data and follow platform privacy requirements.

## 12. Out of Scope for MVP
- Multiplayer
- Daily challenges/events
- Rewarded ads / IAP economy
- Cloud save and account system
- Piece rotation and hold slot (optional future feature)

## 13. Acceptance Criteria (MVP)
A build is accepted when all conditions below pass:
1. User can play a full endless session from start to game-over without blocking bugs.
2. Placement validity is always correct for all catalog pieces.
3. Rows, columns, and 3x3 clears resolve correctly, including simultaneous clears.
4. Game-over detection is correct for all tested board/tray states.
5. Score and best score update and persist correctly between app launches.
6. State restore works when app is backgrounded and reopened.
7. Average gameplay is smooth and responsive on target devices.

## 14. Legal/Branding Notes
- Do not use third-party trademarks, logos, or copyrighted assets from other games.
- Use original name, iconography, UI art, sounds, and store listing content.
- App build MUST include a custom launcher icon (adaptive icon + round variant), not the default Android launcher icon.
