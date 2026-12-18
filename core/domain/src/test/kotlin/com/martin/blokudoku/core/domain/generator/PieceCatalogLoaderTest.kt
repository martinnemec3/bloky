package com.martin.blokudoku.core.domain.generator

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

class PieceCatalogLoaderTest {

    private val loader = PieceCatalogLoader()

    @Test
    fun `loads and normalizes catalog from json`() {
        val json = """
            {
              "catalogVersion": 1,
              "shapes": [
                {
                  "id": "P2_LINE_H",
                  "weight": 0.5,
                  "cells": [[2, 3], [2, 4]]
                }
              ]
            }
        """.trimIndent()

        val catalog = loader.loadFromString(json)

        assertEquals(1, catalog.catalogVersion)
        assertEquals(1, catalog.shapes.size)
        val offsets = catalog.shapes.first().shape.offsets
        assertEquals(0, offsets.minOf { it.row })
        assertEquals(0, offsets.minOf { it.col })
    }

    @Test
    fun `rejects duplicate shape ids`() {
        val json = """
            {
              "catalogVersion": 1,
              "shapes": [
                {"id": "X", "weight": 1.0, "cells": [[0, 0]]},
                {"id": "X", "weight": 1.0, "cells": [[0, 1]]}
              ]
            }
        """.trimIndent()

        assertThrows(IllegalArgumentException::class.java) {
            loader.loadFromString(json)
        }
    }

    @Test
    fun `rejects non-positive weights`() {
        val json = """
            {
              "catalogVersion": 1,
              "shapes": [
                {"id": "X", "weight": 0.0, "cells": [[0, 0]]}
              ]
            }
        """.trimIndent()

        assertThrows(IllegalArgumentException::class.java) {
            loader.loadFromString(json)
        }
    }
}
