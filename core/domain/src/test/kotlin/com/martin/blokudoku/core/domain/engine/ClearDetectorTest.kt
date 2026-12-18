package com.martin.blokudoku.core.domain.engine

import com.martin.blokudoku.core.domain.model.Board
import com.martin.blokudoku.core.domain.model.Cell
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ClearDetectorTest {

    private val detector = ClearDetector()

    @Test
    fun `detect finds completed row`() {
        val board = Board.fromFilledCells((0..8).map { col -> Cell(2, col) })

        val clearSet = detector.detect(board)

        assertEquals(setOf(2), clearSet.rows)
        assertTrue(clearSet.columns.isEmpty())
        assertTrue(clearSet.regions.isEmpty())
    }

    @Test
    fun `detect finds completed column`() {
        val board = Board.fromFilledCells((0..8).map { row -> Cell(row, 7) })

        val clearSet = detector.detect(board)

        assertEquals(setOf(7), clearSet.columns)
        assertTrue(clearSet.rows.isEmpty())
        assertTrue(clearSet.regions.isEmpty())
    }

    @Test
    fun `detect finds completed region`() {
        val filled = mutableListOf<Cell>()
        for (r in 3..5) {
            for (c in 3..5) {
                filled.add(Cell(r, c))
            }
        }
        val board = Board.fromFilledCells(filled)

        val clearSet = detector.detect(board)

        assertEquals(setOf(4), clearSet.regions)
        assertTrue(clearSet.rows.isEmpty())
        assertTrue(clearSet.columns.isEmpty())
    }

    @Test
    fun `cellsToClear returns union without duplicates`() {
        val clearSet = detector.detect(
            Board.fromFilledCells(
                (0..8).map { Cell(0, it) } +
                    (0..8).map { Cell(it, 0) }
            )
        )

        val cells = detector.cellsToClear(clearSet)

        assertEquals(17, cells.size)
        assertTrue(cells.contains(Cell(0, 0)))
    }
}
