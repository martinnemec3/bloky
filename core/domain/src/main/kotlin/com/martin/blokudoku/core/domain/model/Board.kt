package com.martin.blokudoku.core.domain.model

class Board private constructor(
    private val cells: BooleanArray
) {
    fun isFilled(row: Int, col: Int): Boolean = cells[index(row, col)]

    fun isInBounds(row: Int, col: Int): Boolean = row in 0 until SIZE && col in 0 until SIZE

    fun withFilled(fillCells: Collection<Cell>): Board {
        val copy = cells.copyOf()
        fillCells.forEach {
            require(isInBounds(it.row, it.col)) { "Cell out of bounds: $it" }
            copy[index(it.row, it.col)] = true
        }
        return Board(copy)
    }

    fun withCleared(clearCells: Collection<Cell>): Board {
        val copy = cells.copyOf()
        clearCells.forEach {
            require(isInBounds(it.row, it.col)) { "Cell out of bounds: $it" }
            copy[index(it.row, it.col)] = false
        }
        return Board(copy)
    }

    fun countFilled(): Int = cells.count { it }

    fun asBooleanArrayCopy(): BooleanArray = cells.copyOf()

    companion object {
        const val SIZE = 9

        fun empty(): Board = Board(BooleanArray(SIZE * SIZE))

        fun fromFilledCells(filledCells: Collection<Cell>): Board = empty().withFilled(filledCells)

        private fun index(row: Int, col: Int): Int {
            require(row in 0 until SIZE) { "Row out of bounds: $row" }
            require(col in 0 until SIZE) { "Col out of bounds: $col" }
            return row * SIZE + col
        }
    }
}
