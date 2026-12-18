package com.martin.blokudoku.core.domain.engine

import com.martin.blokudoku.core.domain.model.Board
import com.martin.blokudoku.core.domain.model.Cell
import com.martin.blokudoku.core.domain.model.ClearSet

class ClearDetector {
    fun detect(board: Board): ClearSet {
        val rows = mutableSetOf<Int>()
        val cols = mutableSetOf<Int>()
        val regions = mutableSetOf<Int>()

        for (row in 0 until Board.SIZE) {
            if ((0 until Board.SIZE).all { col -> board.isFilled(row, col) }) {
                rows.add(row)
            }
        }

        for (col in 0 until Board.SIZE) {
            if ((0 until Board.SIZE).all { row -> board.isFilled(row, col) }) {
                cols.add(col)
            }
        }

        for (region in 0 until 9) {
            val regionRowStart = (region / 3) * 3
            val regionColStart = (region % 3) * 3
            var allFilled = true
            for (r in regionRowStart until regionRowStart + 3) {
                for (c in regionColStart until regionColStart + 3) {
                    if (!board.isFilled(r, c)) {
                        allFilled = false
                        break
                    }
                }
                if (!allFilled) break
            }
            if (allFilled) regions.add(region)
        }

        return ClearSet(rows = rows, columns = cols, regions = regions)
    }

    fun cellsToClear(clearSet: ClearSet): Set<Cell> {
        val result = mutableSetOf<Cell>()

        clearSet.rows.forEach { row ->
            (0 until Board.SIZE).forEach { col ->
                result.add(Cell(row, col))
            }
        }

        clearSet.columns.forEach { col ->
            (0 until Board.SIZE).forEach { row ->
                result.add(Cell(row, col))
            }
        }

        clearSet.regions.forEach { region ->
            val regionRowStart = (region / 3) * 3
            val regionColStart = (region % 3) * 3
            for (r in regionRowStart until regionRowStart + 3) {
                for (c in regionColStart until regionColStart + 3) {
                    result.add(Cell(r, c))
                }
            }
        }

        return result
    }
}
