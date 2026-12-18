package com.martin.blokudoku.core.domain.engine

import com.martin.blokudoku.core.domain.model.Board
import com.martin.blokudoku.core.domain.model.Cell
import com.martin.blokudoku.core.domain.model.PieceShape
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class PlacementValidatorTest {

    private val validator = PlacementValidator()

    @Test
    fun `valid placement on empty board returns true`() {
        val board = Board.empty()
        val shape = PieceShape("P3_L_RD", listOf(Cell(0, 0), Cell(1, 0), Cell(1, 1)))

        assertTrue(validator.isValid(board, shape, Cell(2, 2)))
    }

    @Test
    fun `placement out of bounds returns false`() {
        val board = Board.empty()
        val shape = PieceShape("P4_LINE_H", listOf(Cell(0, 0), Cell(0, 1), Cell(0, 2), Cell(0, 3)))

        assertFalse(validator.isValid(board, shape, Cell(0, 6)))
    }

    @Test
    fun `placement overlapping filled cell returns false`() {
        val board = Board.fromFilledCells(listOf(Cell(4, 4)))
        val shape = PieceShape("P2_LINE_H", listOf(Cell(0, 0), Cell(0, 1)))

        assertFalse(validator.isValid(board, shape, Cell(4, 3)))
    }

    @Test
    fun `touched cells maps offsets from anchor`() {
        val shape = PieceShape("P3_LINE_V", listOf(Cell(0, 0), Cell(1, 0), Cell(2, 0)))

        val touched = validator.touchedCells(shape, Cell(3, 5))

        assertEquals(listOf(Cell(3, 5), Cell(4, 5), Cell(5, 5)), touched)
    }
}
