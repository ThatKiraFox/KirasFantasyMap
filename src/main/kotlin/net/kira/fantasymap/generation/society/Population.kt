package net.kira.fantasymap.generation.society

import net.kira.fantasymap.generation.general.GenerationContext
import net.kira.fantasymap.generation.general.coefficient
import net.kira.fantasymap.generation.general.reach
import net.kira.fantasymap.generation.general.slope
import net.kira.fantasymap.model.Biomes
import net.kira.fantasymap.model.mapgrid.Cell
import net.kira.fantasymap.model.society.Group
import net.kira.fantasymap.model.society.SettlementPattern
import net.kira.fantasymap.model.society.arableFraction
import net.kira.fantasymap.util.landDistances
import kotlin.math.exp

const val GROUP_MIN_SHARE = 0.01f          // группы меньше этой доли клетки отбрасываются
private const val POPULATION_SMOOTH_PASSES = 5     // сколько раз усредняем плотность с соседями
private const val WATER_BONUS = 1.3f
private const val WATER_STEPS = 2          // сколько клеток от воды считается «рядом»

private val biomesWithWater = setOf(Biomes.GALLERY_FOREST, Biomes.FLOODPLAIN, Biomes.OASIS)

fun assignPopulation(c: GenerationContext) {
    val grid = c.grid
    val size = grid.cells.size
    val nearWater = reach(grid, WATER_STEPS) { it.height <= 0 || it.isLake || it.water >= c.params.riverThreshold }

    // Доминирующая культура клетки: та, у которой больше потенциал. -1: культуры нет.
    val dominantCulture = IntArray(size) { -1 }
    for (cell in grid.cells) {
        var best = 0f
        for (culture in c.cultures) {
            val potential = c.culturePotential[culture.id][cell.id]
            if (potential > best) { best = potential; dominantCulture[cell.id] = culture.id }
        }
    }
    fun patternOf(cell: Cell) = c.cultures.getOrNull(dominantCulture[cell.id])?.settlementPattern ?: SettlementPattern.RURAL

    val base = FloatArray(size)
    for (cell in grid.cells) {
        if (cell.isRemoved || cell.height <= 0) continue
        val biome = cell.biome ?: continue
        var factor = 1f
        if (biome !in biomesWithWater && nearWater[cell.id]) factor *= WATER_BONUS
        factor *= 1f - 0.8f * (cell.height.toFloat() / c.params.maxHeight).coerceIn(0f, 1f)      // высота
        factor *= 1f - 0.8f * (slope(cell) / 40f).coerceIn(0f, 1f)                              // уклон
        factor *= 0.8f + 0.2f * ((cell.temperature + 10f) / 30f).coerceIn(0f, 1f)               // температура
        factor *= raceFactor(c, cell) * cultureFactor(c, cell)
        base[cell.id] = biome.arableFraction() * patternOf(cell).populationCount * factor
    }

    var density = base
    repeat(POPULATION_SMOOTH_PASSES) {
        val next = density.copyOf()
        for (cell in grid.cells) {
            if (cell.isRemoved || cell.height <= 0 || base[cell.id] == 0f) continue   // вода и ледники остаются нулём
            var sum = density[cell.id]
            var k = 1
            for (edge in cell.edges) {
                val other = edge.otherCell(cell) ?: continue
                if (other.isRemoved || other.height <= 0) continue                    // воду не смешиваем, иначе берег размоется
                sum += density[other.id]
                k++
            }
            next[cell.id] = sum / k
        }
        density = next
    }

    // Заполнение: чем дальше от ядра населения, тем меньше людей. Скорость спада у каждой культуры своя.
    val distance = landDistances(grid, c.populationCores, Float.MAX_VALUE)
    for (cell in grid.cells) {
        if (cell.isRemoved || cell.height <= 0) continue
        val pattern = patternOf(cell)
        val fill = if (distance[cell.id] == Float.MAX_VALUE) pattern.fillMin
        else maxOf(pattern.fillMin, exp(-distance[cell.id] / (pattern.fillDecay * coefficient)))
        density[cell.id] *= fill
    }

    var total = 0L
    var maxDensity = 0f
    for (cell in grid.cells) {
        if (cell.isRemoved) continue
        cell.population = (density[cell.id] * cell.statisticalArea(c.params.mercatorProjection)).toInt()
        total += cell.population
        if (density[cell.id] > maxDensity) maxDensity = density[cell.id]
        buildGroups(c, cell)
    }
    grid.maxPopulationDensity = percentile95(grid, density)
    grid.merkatorProjection = c.params.mercatorProjection
    println("population: cores ${c.populationCores.size}, total $total, max density $maxDensity")
}

// Насколько расам в клетке хорошо: средняя плодовитость (по потенциалу) на пригодность лучшей расы.
private fun raceFactor(c: GenerationContext, cell: Cell): Float {
    var sum = 0f
    var weighted = 0f
    var best = 0f
    for (race in c.races) {
        val potential = c.racePotential[race.id][cell.id]
        sum += potential
        weighted += potential * race.fertilityModifier
        if (potential > best) best = potential
    }
    return if (sum > 0f) weighted / sum * best else 0f
}

// Средняя плодовитость культур клетки по их потенциалу. Нет культур: 1.
private fun cultureFactor(c: GenerationContext, cell: Cell): Float {
    var sum = 0f
    var weighted = 0f
    for (culture in c.cultures) {
        val potential = c.culturePotential[culture.id][cell.id]
        sum += potential
        weighted += potential * culture.fertilityModifier
    }
    return if (sum > 0f) weighted / sum else 1f
}

// Доли в клетке: id -> потенциал / сумма. Если потенциала нет совсем, одна запись с id -1.
private fun shares(potential: Array<FloatArray>, cellId: Int): List<Pair<Int, Float>> {
    val total = potential.sumOf { it[cellId].toDouble() }.toFloat()
    if (total <= 0f) return listOf(-1 to 1f)
    return potential.indices.filter { potential[it][cellId] > 0f }.map { it to potential[it][cellId] / total }
}

// Группы = раса × культура × религия, доли перемножаются. Мелкие группы уходят в самую большую.
private fun buildGroups(c: GenerationContext, cell: Cell) {
    cell.groups.clear()
    if (cell.population <= 0) return
    val raceShares = shares(c.racePotential, cell.id)
    val cultureShares = shares(c.culturePotential, cell.id)
    val religionShares = shares(c.religionPotential, cell.id)

    class Candidate(val raceId: Int, val cultureId: Int, val religionId: Int, var share: Float)
    val candidates = ArrayList<Candidate>()
    for ((raceId, raceShare) in raceShares) {
        for ((cultureId, cultureShare) in cultureShares) {
            for ((religionId, religionShare) in religionShares) {
                candidates.add(Candidate(raceId, cultureId, religionId, raceShare * cultureShare * religionShare))
            }
        }
    }
    candidates.sortByDescending { it.share }
    val biggest = candidates[0]
    val kept = candidates.filter { it === biggest || it.share >= GROUP_MIN_SHARE }
    biggest.share += candidates.filter { it !in kept }.sumOf { it.share.toDouble() }.toFloat()

    var left = cell.population
    for (candidate in kept) {
        if (candidate === biggest) continue
        val people = (candidate.share * cell.population).toInt()
        cell.groups.add(Group(candidate.raceId, candidate.cultureId, candidate.religionId, people))
        left -= people
    }
    cell.groups.add(0, Group(biggest.raceId, biggest.cultureId, biggest.religionId, left))   // остаток целиком самой большой
}