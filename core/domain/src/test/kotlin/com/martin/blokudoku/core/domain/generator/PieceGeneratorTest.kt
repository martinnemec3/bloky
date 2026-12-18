package com.martin.blokudoku.core.domain.generator

import com.martin.blokudoku.core.domain.model.Board
import com.martin.blokudoku.core.domain.model.Cell
import com.martin.blokudoku.core.domain.model.PieceShape
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class PieceGeneratorTest {

    @Test
    fun `generateTray retries and produces placeable tray when possible`() {
        val board = Board.fromFilledCells(
            buildList {
                for (r in 0 until 9) {
                    for (c in 0 until 9) {
                        if (!(r == 8 && c == 8)) add(Cell(r, c))
                    }
                }
            }
        )

        val large = PieceShape("LARGE", listOf(Cell(0, 0), Cell(0, 1), Cell(1, 0), Cell(1, 1)))
        val single = PieceShape("SINGLE", listOf(Cell(0, 0)))

        val catalog = PieceCatalog(
            catalogVersion = 1,
            shapes = listOf(
                WeightedPieceShape(large, 0.9),
                WeightedPieceShape(single, 0.1)
            )
        )

        val random = FakeRandomSource(
            listOf(
                0.1, 0.1, 0.1, // First tray: all LARGE (unplaceable)
                0.1, 0.1, 0.95 // Second tray: includes SINGLE (placeable)
            )
        )

        val generator = PieceGenerator(
            catalog = catalog,
            randomSource = random,
            maxPlaceableTrayAttempts = 2
        )

        val tray = generator.generateTray(board)

        assertFalse(tray.availablePieces().all { it.id == "LARGE" })
    }

    @Test
    fun `history penalty does not block generation`() {
        val board = Board.empty()
        val single = PieceShape("SINGLE", listOf(Cell(0, 0)))
        val catalog = PieceCatalog(1, listOf(WeightedPieceShape(single, 1.0)))

        val generator = PieceGenerator(
            catalog = catalog,
            randomSource = FakeRandomSource(List(6) { 0.2 }),
            maxPlaceableTrayAttempts = 1
        )

        val tray1 = generator.generateTray(board)
        val tray2 = generator.generateTray(board)

        assertEquals(3, tray1.availablePieces().size)
        assertEquals(3, tray2.availablePieces().size)
    }
}

private class FakeRandomSource(
    values: List<Double>
) : RandomSource {
    private val queue = ArrayDeque(values)

    override fun nextDouble(): Double {
        return if (queue.isEmpty()) 0.5 else queue.removeFirst()
    }
}
