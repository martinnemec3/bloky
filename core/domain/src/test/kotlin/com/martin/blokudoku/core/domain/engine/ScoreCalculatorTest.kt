package com.martin.blokudoku.core.domain.engine

import com.martin.blokudoku.core.domain.model.ClearSet
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ScoreCalculatorTest {

    @Test
    fun `no clear resets streak and returns placement-only score`() {
        val calculator = ScoreCalculator()

        val result = calculator.calculate(
            placedCellCount = 4,
            clearSet = ClearSet(),
            streakBefore = 3
        )

        assertEquals(4, result.delta)
        assertEquals(0, result.streakAfter)
    }

    @Test
    fun `clear increases streak and adds clear plus combo points`() {
        val calculator = ScoreCalculator(
            ScoreConfig(
                pointsPerPlacedCell = 1,
                rowClearPoints = 10,
                columnClearPoints = 10,
                regionClearPoints = 10,
                comboBonusPerStreak = 2
            )
        )

        val result = calculator.calculate(
            placedCellCount = 3,
            clearSet = ClearSet(rows = setOf(1), columns = setOf(2), regions = emptySet()),
            streakBefore = 1
        )

        // Placement: 3, Clears: 20, Combo at streakAfter=2: +2
        assertEquals(25, result.delta)
        assertEquals(2, result.streakAfter)
    }
}
