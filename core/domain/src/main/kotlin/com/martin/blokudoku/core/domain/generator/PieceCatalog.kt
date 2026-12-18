package com.martin.blokudoku.core.domain.generator

import com.martin.blokudoku.core.domain.model.PieceShape

data class WeightedPieceShape(
    val shape: PieceShape,
    val weight: Double
)

data class PieceCatalog(
    val catalogVersion: Int,
    val shapes: List<WeightedPieceShape>
)
