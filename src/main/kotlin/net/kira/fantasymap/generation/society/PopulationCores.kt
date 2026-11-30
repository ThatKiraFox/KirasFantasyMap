package net.kira.fantasymap.generation.society

import net.kira.fantasymap.generation.general.coefficient
import net.kira.fantasymap.model.mapgrid.Cell
import net.kira.fantasymap.model.mapgrid.MapGrid
import net.kira.fantasymap.model.society.arableFraction
import net.kira.fantasymap.util.landDistances

private const val CORE_MIN_DISTANCE = 250f   // км между ядрами
private const val CORE_MIN_SHARE = 0.5f      // ядро: плотность не ниже этой доли от 95-го перцентиля

// Ядра населения по потенциалу рас: сумма по расам, умноженная на пахотную долю биома.
fun findPopulationCores(grid: MapGrid, potential: Array<FloatArray>): List<Cell> {
    val density = FloatArray(grid.cells.size)
    for (cell in grid.cells) {
        if (cell.isRemoved || cell.height <= 0) continue
        val biome = cell.biome ?: continue
        val total = potential.sumOf { it[cell.id].toDouble() }.toFloat()
        density[cell.id] = total * biome.arableFraction()
    }
    return findCores(grid, density, percentile95(grid, density))
}

fun findCores(grid: MapGrid, density: FloatArray, reference: Float): List<Cell> {
    val candidates = grid.cells
        .filter { !it.isRemoved && it.height > 0 && density[it.id] >= reference * CORE_MIN_SHARE }
        .sortedByDescending { density[it.id] }
    val suppressed = BooleanArray(grid.cells.size)
    val cores = ArrayList<Cell>()
    for (cell in candidates) {
        if (suppressed[cell.id]) continue
        cores.add(cell)
        val near = landDistances(grid, listOf(cell), CORE_MIN_DISTANCE * coefficient)
        for (other in candidates) if (near[other.id] < Float.MAX_VALUE) suppressed[other.id] = true
    }
    return cores
}

fun percentile95(grid: MapGrid, density: FloatArray): Float {
    val positive = grid.cells
        .filter { !it.isRemoved && density[it.id] > 0f }
        .map { density[it.id] }
        .sorted()
    if (positive.isEmpty()) return 0f
    return positive[(positive.size * 0.95f).toInt().coerceAtMost(positive.size - 1)]
}