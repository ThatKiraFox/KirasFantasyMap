package net.kira.fantasymap.generation.society

import net.kira.fantasymap.generation.general.coefficient
import net.kira.fantasymap.model.mapgrid.Cell
import net.kira.fantasymap.model.mapgrid.MapGrid
import net.kira.fantasymap.model.society.Culture
import net.kira.fantasymap.model.society.Religion
import java.util.PriorityQueue
import kotlin.math.hypot

private const val RELIGION_BASE_KM = 1500f   // базовая дальность религии, умножается на expansionModificator формы
private const val RIVER_COST = 2f            // во сколько раз дороже пройти клетку с рекой
private const val WATER_COST = 5f            // то же для клетки воды (чем больше клеток воды, тем больше потеряно)

// Потенциал каждой культуры в каждой клетке: potential[id культуры][id клетки], от 0 до 1.
fun expandCultures(grid: MapGrid, cultures: List<Culture>, cores: Map<Cell, Culture>, riverThreshold: Float): Array<FloatArray> {
    val result = Array(cultures.size) { FloatArray(grid.cells.size) }
    for ((cell, culture) in cores) result[culture.id] = spread(grid, cell, culture.expansionKm, riverThreshold)
    return result
}

// То же для религий.
fun expandReligions(grid: MapGrid, religions: List<Religion>, cores: Map<Cell, Religion>, riverThreshold: Float): Array<FloatArray> {
    val result = Array(religions.size) { FloatArray(grid.cells.size) }
    for ((cell, religion) in cores) {
        result[religion.id] = spread(grid, cell, RELIGION_BASE_KM * religion.form.expansionModificator, riverThreshold)
    }
    return result
}

// От ядра по соседям: потенциал = 1 - пройденная цена / дальность. Дойдя до 0, распространение останавливается.
private fun spread(grid: MapGrid, core: Cell, reachKm: Float, riverThreshold: Float): FloatArray {
    val reach = reachKm * coefficient
    val cost = FloatArray(grid.cells.size) { Float.MAX_VALUE }
    val queue = PriorityQueue<Pair<Float, Cell>>(compareBy { it.first })
    cost[core.id] = 0f
    queue.add(0f to core)
    while (queue.isNotEmpty()) {
        val (spent, cell) = queue.poll()
        if (spent > cost[cell.id]) continue
        val (cx, cy) = cell.getCenter()
        for (edge in cell.edges) {
            val other = edge.otherCell(cell) ?: continue
            if (other.isRemoved) continue
            val (ox, oy) = other.getCenter()
            val factor = when {
                other.height <= 0 || other.isLake -> WATER_COST
                other.water >= riverThreshold -> RIVER_COST
                else -> 1f
            }
            val next = spent + hypot(ox - cx, oy - cy) * factor
            if (next < cost[other.id] && next < reach) {
                cost[other.id] = next
                queue.add(next to other)
            }
        }
    }
    return FloatArray(grid.cells.size) { if (cost[it] == Float.MAX_VALUE) 0f else 1f - cost[it] / reach }
}