package com.martin.blokudoku.core.domain.model

data class PieceShape(
    val id: String,
    val offsets: List<Cell>
) {
    init {
        require(offsets.isNotEmpty()) { "PieceShape must contain at least one cell." }
        require(offsets.size <= 5) { "PieceShape cannot contain more than five cells in MVP." }
        require(offsets.toSet().size == offsets.size) { "PieceShape contains duplicate offsets." }
    }
}
