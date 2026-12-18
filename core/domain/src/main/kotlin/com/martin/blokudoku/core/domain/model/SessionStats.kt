package com.martin.blokudoku.core.domain.model

data class SessionStats(
    val placedPieces: Int = 0,
    val rowClears: Int = 0,
    val columnClears: Int = 0,
    val regionClears: Int = 0
)
