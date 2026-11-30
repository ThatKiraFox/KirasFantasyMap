package net.kira.fantasymap.generation.society

import net.kira.fantasymap.generation.general.coefficient
import net.kira.fantasymap.model.mapgrid.MapGrid
import net.kira.fantasymap.model.society.race.LivingPreference
import net.kira.fantasymap.model.society.race.Race
import net.kira.fantasymap.util.landDistances


private const val LEAK = 0.5f          // какая доля «силы» соседей перетекает в клетку
private const val LEAK_PASSES = 3      // на сколько клеток вглубь может протечь раса

// Потенциал каждой расы в каждой клетке: potential[раса][id клетки]. 0: раса там не селится.
fun assignRacePotential(grid: MapGrid, races: List<Race>): Array<FloatArray> {
    val size = grid.cells.size
    val isLand = BooleanArray(size) { grid.cells[it].let { c -> !c.isRemoved && c.height > 0 } }
    val potential = Array(races.size) { FloatArray(size) }

    val waterSources = grid.cells.filter { !it.isRemoved && (it.height <= 0 || it.isLake) }
    val reach = races.flatMap { it.livingPreferences }
        .filterIsInstance<LivingPreference.Coastal>()
        .maxOfOrNull { it.maxDistanceKm * coefficient } ?: 0f
    val waterDistance = landDistances(grid, waterSources, reach)

    // Пригодность клетки: 1 + сумма weight совпавших условий, не ниже нуля.
    for ((r, race) in races.withIndex()) {
        for (cell in grid.cells) {
            if (!isLand[cell.id]) continue
            var factor = 1f
            for (preference in race.livingPreferences) {
                val matches = when (preference) {
                    is LivingPreference.Biome -> cell.biome == preference.biome
                    is LivingPreference.Elevation -> cell.height in preference.range
                    is LivingPreference.Coastal -> waterDistance[cell.id] <= preference.maxDistanceKm * coefficient
                }
                if (matches) factor += preference.weight
            }
            potential[r][cell.id] = factor.coerceAtLeast(0f)
        }
    }

    // Протечка: доминирующая у соседей раса просачивается в клетку, даже если та ей не подходит.
    repeat(LEAK_PASSES) {
        val influence = Array(races.size) { FloatArray(size) }       // потенциал × доля расы в клетке
        for (cell in grid.cells) {
            if (!isLand[cell.id]) continue
            val total = races.indices.sumOf { potential[it][cell.id].toDouble() }.toFloat()
            if (total <= 0f) continue
            for (r in races.indices) influence[r][cell.id] = potential[r][cell.id] * potential[r][cell.id] / total
        }
        for (cell in grid.cells) {
            if (!isLand[cell.id]) continue
            val neighbors = cell.edges.mapNotNull { it.otherCell(cell) }.filter { isLand[it.id] }
            if (neighbors.isEmpty()) continue
            for (r in races.indices) {
                val mean = neighbors.sumOf { influence[r][it.id].toDouble() }.toFloat() / neighbors.size
                potential[r][cell.id] = maxOf(potential[r][cell.id], LEAK * mean)
            }
        }
    }
    return potential
}