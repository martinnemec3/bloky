package com.martin.blokudoku.core.domain.model

data class Tray(val slots: List<PieceShape?>) {
    init {
        require(slots.size == 3) { "Tray must always contain exactly three slots in MVP." }
    }

    fun pieceAt(index: Int): PieceShape? {
        require(index in 0..2) { "Tray index out of range: $index" }
        return slots[index]
    }

    fun consume(index: Int): Tray {
        require(index in 0..2) { "Tray index out of range: $index" }
        if (slots[index] == null) return this
        val mutable = slots.toMutableList()
        mutable[index] = null
        return Tray(mutable)
    }

    fun availablePieces(): List<PieceShape> = slots.filterNotNull()

    fun isEmpty(): Boolean = slots.all { it == null }

    companion object {
        fun fromPieces(pieces: List<PieceShape>): Tray {
            require(pieces.size == 3) { "Tray must contain exactly three pieces." }
            return Tray(pieces)
        }
    }
}
