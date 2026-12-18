package com.martin.blokudoku.core.domain.generator

import com.martin.blokudoku.core.domain.model.Cell
import com.martin.blokudoku.core.domain.model.PieceShape
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

class PieceCatalogLoader(
    private val json: Json = Json { ignoreUnknownKeys = false }
) {
    fun loadFromString(raw: String): PieceCatalog {
        val dto = json.decodeFromString<CatalogDto>(raw)
        require(dto.catalogVersion > 0) { "catalogVersion must be positive." }

        val seenIds = mutableSetOf<String>()
        val shapes = dto.shapes.map { entry ->
            require(seenIds.add(entry.id)) { "Duplicate shape id: ${entry.id}" }
            require(entry.weight > 0.0) { "Shape weight must be positive for id ${entry.id}" }
            require(entry.cells.isNotEmpty()) { "Shape must contain cells for id ${entry.id}" }
            require(entry.cells.size <= 5) { "Shape cannot contain more than 5 cells in MVP: ${entry.id}" }

            val offsets = entry.cells.map { cell -> Cell(cell[0], cell[1]) }
            require(offsets.toSet().size == offsets.size) { "Duplicate cell offsets for id ${entry.id}" }

            val normalized = normalizeOffsets(offsets)
            val pieceShape = PieceShape(id = entry.id, offsets = normalized)
            WeightedPieceShape(shape = pieceShape, weight = entry.weight)
        }

        return PieceCatalog(catalogVersion = dto.catalogVersion, shapes = shapes)
    }

    private fun normalizeOffsets(offsets: List<Cell>): List<Cell> {
        val minRow = offsets.minOf { it.row }
        val minCol = offsets.minOf { it.col }
        return offsets.map { Cell(it.row - minRow, it.col - minCol) }
    }
}

@Serializable
private data class CatalogDto(
    val catalogVersion: Int,
    val shapes: List<CatalogShapeDto>
)

@Serializable
private data class CatalogShapeDto(
    val id: String,
    val weight: Double,
    val cells: List<List<Int>>
) {
    init {
        require(cells.all { it.size == 2 }) { "Each cell coordinate must contain exactly two integers." }
    }
}
