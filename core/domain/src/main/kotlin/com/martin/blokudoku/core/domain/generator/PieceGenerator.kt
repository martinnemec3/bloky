package com.martin.blokudoku.core.domain.generator

import com.martin.blokudoku.core.domain.engine.GameOverChecker
import com.martin.blokudoku.core.domain.model.Board
import com.martin.blokudoku.core.domain.model.PieceShape
import com.martin.blokudoku.core.domain.model.Tray
import kotlin.math.max

class PieceGenerator(
    private val catalog: PieceCatalog,
    private val randomSource: RandomSource = KotlinRandomSource(),
    private val gameOverChecker: GameOverChecker = GameOverChecker(),
    private val historyWindowSize: Int = 8,
    private val recentPenaltyFactor: Double = 0.65,
    private val maxPlaceableTrayAttempts: Int = 12
) {
    private val recentHistory = ArrayDeque<String>()

    fun generateTray(board: Board): Tray {
        var fallbackTray: Tray? = null

        repeat(maxPlaceableTrayAttempts) {
            val sampledPieces = List(3) { sampleShape() }
            val tray = Tray.fromPieces(sampledPieces)
            fallbackTray = tray

            if (!gameOverChecker.isGameOver(board, tray)) {
                recordHistory(sampledPieces)
                return tray
            }
        }

        val tray = fallbackTray ?: Tray.fromPieces(List(3) { sampleShape() })
        recordHistory(tray.availablePieces())
        return tray
    }

    private fun sampleShape(): PieceShape {
        require(catalog.shapes.isNotEmpty()) { "Catalog cannot be empty." }

        val entries = catalog.shapes.map { weighted ->
            val penaltyApplied = if (recentHistory.contains(weighted.shape.id)) recentPenaltyFactor else 1.0
            weighted to max(0.000001, weighted.weight * penaltyApplied)
        }

        val totalWeight = entries.sumOf { it.second }
        var threshold = randomSource.nextDouble() * totalWeight

        for ((entry, effectiveWeight) in entries) {
            threshold -= effectiveWeight
            if (threshold <= 0.0) {
                return entry.shape
            }
        }

        return entries.last().first.shape
    }

    private fun recordHistory(newPieces: List<PieceShape>) {
        newPieces.forEach { piece ->
            recentHistory.addLast(piece.id)
        }
        while (recentHistory.size > historyWindowSize) {
            recentHistory.removeFirst()
        }
    }
}
