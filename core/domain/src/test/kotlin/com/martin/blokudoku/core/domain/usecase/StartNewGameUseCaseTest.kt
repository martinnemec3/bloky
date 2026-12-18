package com.martin.blokudoku.core.domain.usecase

import com.martin.blokudoku.core.domain.generator.PieceCatalog
import com.martin.blokudoku.core.domain.generator.PieceGenerator
import com.martin.blokudoku.core.domain.generator.WeightedPieceShape
import com.martin.blokudoku.core.domain.model.Cell
import com.martin.blokudoku.core.domain.model.PieceShape
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class StartNewGameUseCaseTest {

    @Test
    fun `starts with empty board and full tray`() {
        val catalog = PieceCatalog(
            catalogVersion = 1,
            shapes = listOf(
                WeightedPieceShape(
                    PieceShape("single", listOf(Cell(0, 0))),
                    1.0
                )
            )
        )
        val useCase = StartNewGameUseCase(PieceGenerator(catalog))

        val state = useCase(bestScore = 42)

        assertEquals(0, state.board.countFilled())
        assertEquals(3, state.tray.availablePieces().size)
        assertEquals(42, state.bestScore)
        assertTrue(state.score == 0)
    }
}
