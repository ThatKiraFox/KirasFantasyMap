package net.kira.fantasymap.generation.society

import net.kira.fantasymap.generation.AREA_THRESHOLD
import net.kira.fantasymap.generation.general.GenerationContext
import net.kira.fantasymap.generation.popPotential
import net.kira.fantasymap.model.MagicEra
import net.kira.fantasymap.model.mapgrid.Cell
import kotlin.math.roundToInt

private const val W_POP = 0.30f          // население в областях религии
private const val W_AFFINITY = 0.30f     // ReligionType.magicAffinity
private const val W_RACE = 0.40f         // Race.magicUsers
private const val SMOOTH_PASSES = 5

fun assignMagicEra(c: GenerationContext) {
    val max = c.params.maxMagicEra
    if (max.ordinal == 0) {
        for (cell in c.grid.cells) cell.magicEra = max
        return
    }

    val areas = c.religions.associate { religion ->
        religion.id to c.grid.cells.filter {
            !it.isRemoved && it.height > 0 && c.religionPotential[religion.id][it.id] >= AREA_THRESHOLD
        }
    }
    val pops = areas.mapValues { (_, area) -> popPotential(area, c) }
    val maxPop = pops.values.maxOrNull()?.takeIf { it > 0f } ?: 1f
    val religionScores = c.religions.associate {
        it.id to W_POP * pops.getValue(it.id) / maxPop + W_AFFINITY * it.type.magicAffinity
    }

    val land = c.grid.cells.filter { !it.isRemoved && it.height > 0 }
    var score = FloatArray(c.grid.cells.size)
    for (cell in land) score[cell.id] = cellScore(cell, religionScores, c)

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

    // Делим на лучшую клетку, чтобы максимальная эпоха достигалась.
    val best = land.maxOfOrNull { score[it.id] }?.takeIf { it > 0f } ?: 1f
    for (cell in land) {
        val index = (score[cell.id] / best * max.ordinal).roundToInt().coerceIn(0, max.ordinal)
        cell.magicEra = MagicEra.entries[index]
    }
    println("magic era: ${land.groupingBy { it.magicEra }.eachCount()}")
}

// Религии и расы клетки, взвешенные по их потенциалу.
private fun cellScore(cell: Cell, religionScores: Map<Int, Float>, c: GenerationContext): Float {
    var religionSum = 0f
    var religionTotal = 0f
    for (religion in c.religions) {
        val p = c.religionPotential[religion.id][cell.id]
        religionSum += p * religionScores.getValue(religion.id)
        religionTotal += p
    }
    var raceSum = 0f
    var raceTotal = 0f
    for (race in c.races) {
        val p = c.racePotential[race.id][cell.id]
        raceSum += p * race.magicUsers
        raceTotal += p
    }
    val religionPart = if (religionTotal > 0f) religionSum / religionTotal else 0f
    val racePart = if (raceTotal > 0f) raceSum / raceTotal else 0f
    return (religionPart + W_RACE * racePart) * c.params.eraMod
}