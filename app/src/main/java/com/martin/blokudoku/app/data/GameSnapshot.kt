package com.martin.blokudoku.app.data

import kotlinx.serialization.Serializable

@Serializable
data class GameSnapshot(
    val board: List<Int>,
    val tray: List<PieceSnapshot?>,
    val score: Int,
    val bestScore: Int,
    val streak: Int,
    val turnIndex: Long,
    val stats: SessionStatsSnapshot,
    val status: String
)

@Serializable
data class PieceSnapshot(
    val id: String,
    val offsets: List<CellSnapshot>
)

@Serializable
data class CellSnapshot(
    val row: Int,
    val col: Int
)

@Serializable
data class SessionStatsSnapshot(
    val placedPieces: Int,
    val rowClears: Int,
    val columnClears: Int,
    val regionClears: Int
)
