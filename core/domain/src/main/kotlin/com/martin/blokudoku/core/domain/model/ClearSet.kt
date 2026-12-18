package com.martin.blokudoku.core.domain.model

data class ClearSet(
    val rows: Set<Int> = emptySet(),
    val columns: Set<Int> = emptySet(),
    val regions: Set<Int> = emptySet()
) {
    fun isEmpty(): Boolean = rows.isEmpty() && columns.isEmpty() && regions.isEmpty()
}
