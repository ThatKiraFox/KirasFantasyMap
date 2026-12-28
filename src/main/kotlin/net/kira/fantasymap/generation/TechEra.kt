package net.kira.fantasymap.generation

import net.kira.fantasymap.generation.general.GenerationContext
import net.kira.fantasymap.model.TechEra
import net.kira.fantasymap.model.mapgrid.Cell
import net.kira.fantasymap.model.society.arableFraction
import kotlin.math.roundToInt
import kotlin.random.Random

private const val W_AREA = 0.30f
private const val W_CONN = 0.25f
private const val W_POP = 0.45f
internal const val AREA_THRESHOLD = 0.1f      // с какого culturePotential клетка входит в территорию культуры
private const val MOUNTAIN_HEIGHT = 2500     // подобрать на карте
private const val SMOOTH_PASSES = 5

fun assignTechEra(c: GenerationContext) {
    val max = c.params.maxTechEra
    if (max.ordinal == 0) {
        for (cell in c.grid.cells) cell.techEra = max
        return
    }
    val scores = cultureScores(c)
    var score = FloatArray(c.grid.cells.size)
    val land = c.grid.cells.filter { !it.isRemoved && it.height > 0 }
    for (cell in land) score[cell.id] = cellScore(cell, scores, c)

    repeat(SMOOTH_PASSES) {
        val next = score.copyOf()
        for (cell in land) {
            var sum = score[cell.id]
            var count = 1
            for (other in c.grid.neighbors(cell)) {
                if (other.height <= 0) continue
                sum += score[other.id]
                count++
            }
            next[cell.id] = sum / count
        }
        score = next
    }

    for (cell in land) {
        cell.techEra = TechEra.entries[(score[cell.id] * max.ordinal).roundToInt().coerceIn(0, max.ordinal)]
    }
    println("tech era: ${land.groupingBy { it.techEra }.eachCount()}")
}

// Оценка каждой культуры по её id, лучшая равна 1.
private fun cultureScores(c: GenerationContext): Map<Int, Float> {
    val areas = c.cultures.associate { culture ->
        culture.id to c.grid.cells.filter {
            !it.isRemoved && it.height > 0 && c.culturePotential[culture.id][it.id] >= AREA_THRESHOLD
        }
    }
    val pops = areas.mapValues { (_, area) -> popPotential(area, c) }
    val maxArea = areas.values.maxOfOrNull { it.size }?.takeIf { it > 0 } ?: 1
    val maxPop = pops.values.maxOrNull()?.takeIf { it > 0f } ?: 1f

    val raw = c.cultures.associate { culture ->
        val area = areas.getValue(culture.id)
        var score = 0f
        if (area.isNotEmpty()) {
            score = W_AREA * area.size / maxArea +
                    W_CONN * connectivityOf(area, c) +
                    W_POP * pops.getValue(culture.id) / maxPop
            score *= culture.settlementPattern.techEraModifier
            score *= 0.9f + 0.2f * Random(c.params.seed + culture.id).nextFloat()
        }
        culture.id to score
    }
    val best = raw.values.maxOrNull()?.takeIf { it > 0f } ?: 1f
    return raw.mapValues { it.value / best }
}

// Средний по территории потенциал рас с учётом плодородия.
internal fun popPotential(area: List<Cell>, c: GenerationContext): Float {
    if (area.isEmpty()) return 0f
    var sum = 0f
    for (cell in area) {
        val biome = cell.biome ?: continue
        var races = 0f
        for (potential in c.racePotential) races += potential[cell.id]
        sum += races * biome.arableFraction()
    }
    return sum / area.size
}

// Доля территории в самом большом куске без гор.
private fun connectivityOf(area: List<Cell>, c: GenerationContext): Float {
    if (area.isEmpty()) return 0f
    val left = area.filterTo(HashSet()) { it.height < MOUNTAIN_HEIGHT }
    var biggest = 0
    while (left.isNotEmpty()) {
        val first = left.first()
        left.remove(first)
        val queue = arrayListOf(first)
        var i = 0
        while (i < queue.size) {
            for (other in c.grid.neighbors(queue[i++])) if (left.remove(other)) queue.add(other)
        }
        biggest = maxOf(biggest, queue.size)
    }
    return biggest.toFloat() / area.size
}

private fun cellScore(cell: Cell, scores: Map<Int, Float>, c: GenerationContext): Float {
    var weighted = 0f
    var total = 0f
    for (culture in c.cultures) {
        val p = c.culturePotential[culture.id][cell.id]
        if (p <= 0f) continue
        weighted += p * scores.getValue(culture.id)
        total += p
    }
    return if (total > 0f) (weighted / total) * c.params.eraMod else 0f
}