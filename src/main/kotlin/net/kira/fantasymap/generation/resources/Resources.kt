package net.kira.fantasymap.generation.resources

import net.kira.fantasymap.generation.general.coefficient
import net.kira.fantasymap.model.mapgrid.Cell
import net.kira.fantasymap.model.mapgrid.MapGrid
import net.kira.fantasymap.model.resourses.Resource
import net.kira.fantasymap.model.resourses.ResourceGroup
import net.kira.fantasymap.model.resourses.ResourceSpawnAreas
import net.kira.fantasymap.model.resourses.ResourceType
import net.kira.fantasymap.util.landDistances
import kotlin.random.Random

private const val NOISE = 0.2f          // на сколько количество в клетке может отличаться от среднего, в долях
private const val LEAK = 0.3f           // какая доля количества перетекает в соседнюю клетку
private const val LEAK_CHANCE = 0.5f    // шанс, что соседняя клетка получит протечку

// Природные и выращиваемые. Создаваемые генерируются отдельным шагом после городов и путей.
fun assignResources(grid: MapGrid, resources: List<Resource>, seed: Long, riverThreshold: Float) {
    for (cell in grid.cells) cell.resource.clear()
    val land = grid.cells.filter { !it.isRemoved && it.height > 0 }
    val waterSources = grid.cells.filter { !it.isRemoved && (it.height <= 0 || it.isLake) }
    val reach = resources.flatMap { it.areas }
        .filterIsInstance<ResourceSpawnAreas.Coastal>()
        .maxOfOrNull { it.maxDistanceKm * coefficient } ?: 0f
    val waterDistance = landDistances(grid, waterSources, reach)
    val size = grid.cells.size

    for ((id, resource) in resources.withIndex()) {
        if (resource.type == ResourceType.CRAFTABLE) continue
        val random = Random(seed + 7 + id)
        val chance = resource.rarity.spawnModifier.coerceAtMost(1f)
        val base = resource.amount * resource.rarity.spawnModifier
        val core = BooleanArray(size)
        val amount = FloatArray(size)

        for (cell in land) {
            if (!suits(cell, resource, waterDistance, riverThreshold)) continue
            if (random.nextFloat() >= chance) continue
            core[cell.id] = true
            amount[cell.id] = base * (1f + (random.nextFloat() * 2f - 1f) * NOISE)
        }

        // Протечка: соседи ядра получают часть его количества, даже если им не подходят предпочтения.
        for (cell in land) {
            if (core[cell.id]) continue
            if (resource.type == ResourceType.AGRARIAN && cell.population <= 0) continue
            val near = grid.neighbors(cell).filter { core[it.id] }
            if (near.isEmpty() || random.nextFloat() >= LEAK_CHANCE) continue
            amount[cell.id] = near.maxOf { amount[it.id] } * LEAK
        }

        for (cell in land) if (amount[cell.id] > 0f) cell.resource.add(ResourceGroup(id, amount[cell.id]))
    }
    println("resources: cells with resources ${land.count { it.resource.isNotEmpty() }} of ${land.size}")
}

private fun suits(cell: Cell, resource: Resource, waterDistance: FloatArray, riverThreshold: Float): Boolean {
    if (resource.type == ResourceType.AGRARIAN && cell.population <= 0) return false
    return resource.areas.groupBy { it::class }.values.all { group ->
        group.any { area ->
            when (area) {
                is ResourceSpawnAreas.Biome -> cell.biome == area.biome
                is ResourceSpawnAreas.Elevation -> cell.height in area.range
                is ResourceSpawnAreas.Coastal -> waterDistance[cell.id] <= area.maxDistanceKm * coefficient
                is ResourceSpawnAreas.Temperature -> cell.temperature >= area.range.first && cell.temperature <= area.range.last
                ResourceSpawnAreas.River -> cell.water >= riverThreshold
            }
        }
    }
}