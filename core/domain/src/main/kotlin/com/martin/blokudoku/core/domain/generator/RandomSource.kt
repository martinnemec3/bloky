package com.martin.blokudoku.core.domain.generator

import kotlin.random.Random

interface RandomSource {
    fun nextDouble(): Double
}

class KotlinRandomSource(
    private val random: Random = Random.Default
) : RandomSource {
    override fun nextDouble(): Double = random.nextDouble()
}
