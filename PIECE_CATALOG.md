# Piece Catalog Specification (MVP v1)

## 1. Coordinate System
- Each piece is defined as a set of integer offsets relative to an anchor cell `(0,0)`.
- Offset tuple format: `(dr, dc)` where:
  - `dr` = row delta
  - `dc` = column delta
- Board placement maps each offset to absolute board cell:
  - `row = anchorRow + dr`
  - `col = anchorCol + dc`
- Rotation is disabled in MVP, so each piece has one fixed orientation.

## 2. Shape Set Goals
- Cover easy, medium, and hard placement profiles.
- Include line, square, L, T, zigzag, and sparse-like tactical variants.
- Keep cell counts between 1 and 5.

## 3. Canonical Shape IDs and Definitions

## 3.1 Mono
- `P1_SINGLE`
  - Cells: 1
  - Offsets: `(0,0)`

## 3.2 Domino
- `P2_LINE_H`
  - Cells: 2
  - Offsets: `(0,0) (0,1)`
- `P2_LINE_V`
  - Cells: 2
  - Offsets: `(0,0) (1,0)`

## 3.3 Triominoes
- `P3_LINE_H`
  - Cells: 3
  - Offsets: `(0,0) (0,1) (0,2)`
- `P3_LINE_V`
  - Cells: 3
  - Offsets: `(0,0) (1,0) (2,0)`
- `P3_L_RD`
  - Cells: 3
  - Offsets: `(0,0) (1,0) (1,1)`
- `P3_L_LD`
  - Cells: 3
  - Offsets: `(0,1) (1,0) (1,1)`
- `P3_L_RU`
  - Cells: 3
  - Offsets: `(0,0) (0,1) (1,0)`
- `P3_L_LU`
  - Cells: 3
  - Offsets: `(0,0) (0,1) (1,1)`

## 3.4 Tetromino-like (Fixed Orientation Variants)
- `P4_LINE_H`
  - Cells: 4
  - Offsets: `(0,0) (0,1) (0,2) (0,3)`
- `P4_LINE_V`
  - Cells: 4
  - Offsets: `(0,0) (1,0) (2,0) (3,0)`
- `P4_SQUARE_2X2`
  - Cells: 4
  - Offsets: `(0,0) (0,1) (1,0) (1,1)`
- `P4_L_LONG_RD`
  - Cells: 4
  - Offsets: `(0,0) (1,0) (2,0) (2,1)`
- `P4_L_LONG_LD`
  - Cells: 4
  - Offsets: `(0,1) (1,1) (2,0) (2,1)`
- `P4_L_LONG_RU`
  - Cells: 4
  - Offsets: `(0,0) (0,1) (1,0) (2,0)`
- `P4_L_LONG_LU`
  - Cells: 4
  - Offsets: `(0,0) (0,1) (1,1) (2,1)`
- `P4_T_UP`
  - Cells: 4
  - Offsets: `(0,0) (0,1) (0,2) (1,1)`
- `P4_T_DOWN`
  - Cells: 4
  - Offsets: `(0,1) (1,0) (1,1) (1,2)`
- `P4_T_LEFT`
  - Cells: 4
  - Offsets: `(0,1) (1,0) (1,1) (2,1)`
- `P4_T_RIGHT`
  - Cells: 4
  - Offsets: `(0,0) (1,0) (1,1) (2,0)`
- `P4_Z_H`
  - Cells: 4
  - Offsets: `(0,0) (0,1) (1,1) (1,2)`
- `P4_S_H`
  - Cells: 4
  - Offsets: `(0,1) (0,2) (1,0) (1,1)`
- `P4_Z_V`
  - Cells: 4
  - Offsets: `(0,1) (1,0) (1,1) (2,0)`
- `P4_S_V`
  - Cells: 4
  - Offsets: `(0,0) (1,0) (1,1) (2,1)`

## 3.5 Pentomino-like (Simplified Set)
- `P5_LINE_H`
  - Cells: 5
  - Offsets: `(0,0) (0,1) (0,2) (0,3) (0,4)`
- `P5_LINE_V`
  - Cells: 5
  - Offsets: `(0,0) (1,0) (2,0) (3,0) (4,0)`
- `P5_PLUS`
  - Cells: 5
  - Offsets: `(0,1) (1,0) (1,1) (1,2) (2,1)`
- `P5_L_LONG`
  - Cells: 5
  - Offsets: `(0,0) (1,0) (2,0) (3,0) (3,1)`
- `P5_T_LONG`
  - Cells: 5
  - Offsets: `(0,0) (0,1) (0,2) (1,1) (2,1)`

## 4. Spawn Weights (Initial Balance Pass)
Use these normalized weights for piece sampling (pre-fairness adjustment):
- 1-cell: 0.10
- 2-cell total: 0.16
- 3-cell total: 0.28
- 4-cell total: 0.30
- 5-cell total: 0.16

Within each size bucket, distribute weight evenly across shapes of that size.

Rationale:
- Keep game from over-saturating with difficult large pieces early.
- Preserve tactical variety with enough 3/4-cell options.

## 5. Fairness Guard Rules
1. Maintain `recentHistory` (last 8 generated shape IDs).
2. If candidate appears in history, reduce its effective weight by 35%.
3. Generate tray of 3 pieces.
4. Validate tray placeability against current board.
5. If no piece is placeable and at least one placeable tray exists in search attempts:
  - Retry up to 12 attempts with different random samples.
6. If still impossible, accept dead tray (near-endgame fallback).

## 6. Serialization Format (Suggested)

```json
{
  "catalogVersion": 1,
  "shapes": [
    {
      "id": "P3_L_RD",
      "weight": 0.02,
      "cells": [[0,0], [1,0], [1,1]]
    }
  ]
}
```

## 7. Validation Rules for Loader
- Shape IDs must be unique.
- Each shape must contain 1..5 cells.
- Offsets in one shape must be unique.
- Cell coordinates should be normalized so minimum `dr` and `dc` are 0.
- Weight must be positive.

## 8. Test Matrix Requirements
- Catalog loads without parse errors.
- All shapes pass normalization checks.
- Placement validator succeeds on known valid anchors and rejects out-of-bounds anchors.
- Generator honors relative size distribution over large sample runs.
- Fairness guard reduces immediate repeats vs. pure weighted random baseline.

## 9. Future Extensions
- Optional rotation-enabled shape derivatives.
- Theme-specific seasonal shape packs.
- Difficulty tiers that shift weight profiles over session length.
