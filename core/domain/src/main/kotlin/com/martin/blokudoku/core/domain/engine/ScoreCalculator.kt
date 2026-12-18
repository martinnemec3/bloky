package com.martin.blokudoku.core.domain.engine

import com.martin.blokudoku.core.domain.model.ClearSet

data class ScoreConfig(
    val pointsPerPlacedCell: Int = 1,
    val rowClearPoints: Int = 9,
    val columnClearPoints: Int = 9,
    val regionClearPoints: Int = 9,
    val comboBonusPerStreak: Int = 2
)

data class ScoreOutcome(
    val delta: Int,
    val streakAfter: Int
)

class ScoreCalculator(
    private val config: ScoreConfig = ScoreConfig()
) {
    fun calculate(placedCellCount: Int, clearSet: ClearSet, streakBefore: Int): ScoreOutcome {
        require(placedCellCount > 0) { "placedCellCount must be positive." }

        val hasClear = !clearSet.isEmpty()
        val streakAfter = if (hasClear) streakBefore + 1 else 0

        val placementPoints = placedCellCount * config.pointsPerPlacedCell
        val clearPoints =
            clearSet.rows.size * config.rowClearPoints +
                clearSet.columns.size * config.columnClearPoints +
                clearSet.regions.size * config.regionClearPoints
        val comboBonus = if (hasClear) (streakAfter - 1) * config.comboBonusPerStreak else 0

        return ScoreOutcome(delta = placementPoints + clearPoints + comboBonus, streakAfter = streakAfter)
    }
}
