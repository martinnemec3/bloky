package com.martin.blokudoku.core.domain.engine

import com.martin.blokudoku.core.domain.model.Board
import com.martin.blokudoku.core.domain.model.Cell
import com.martin.blokudoku.core.domain.model.PieceShape
import com.martin.blokudoku.core.domain.model.Tray
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class GameOverCheckerTest {

    private val checker = GameOverChecker()

    @Test
    fun `returns false when at least one tray piece can be placed`() {
        val board = Board.empty()
        val tray = Tray.fromPieces(
            listOf(
                PieceShape("single", listOf(Cell(0, 0))),
                PieceShape("line2", listOf(Cell(0, 0), Cell(0, 1))),
                PieceShape("line3", listOf(Cell(0, 0), Cell(1, 0), Cell(2, 0)))
            )
        )

        assertFalse(checker.isGameOver(board, tray))
    }

    @Test
    fun `returns true when all tray pieces are unplaceable`() {
        val allButCenterFilled = buildList {
            for (r in 0 until 9) {
                for (c in 0 until 9) {
                    if (!(r == 4 && c == 4)) add(Cell(r, c))
                }
            }
        }
        val board = Board.fromFilledCells(allButCenterFilled)
        val tray = Tray.fromPieces(
            listOf(
                PieceShape("domino", listOf(Cell(0, 0), Cell(0, 1))),
                PieceShape("line3", listOf(Cell(0, 0), Cell(1, 0), Cell(2, 0))),
                PieceShape("square", listOf(Cell(0, 0), Cell(0, 1), Cell(1, 0), Cell(1, 1)))
            )
        )

        assertTrue(checker.isGameOver(board, tray))
    }
}
