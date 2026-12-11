package net.kira.fantasymap.util

import net.kira.fantasymap.model.mapgrid.Cell
import net.kira.fantasymap.model.mapgrid.MapGrid
import java.util.PriorityQueue
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sign

// Расстояние по суше от ближайшего из sources, не дальше limit. Float.MAX_VALUE: не достигнуто.
fun landDistances(grid: MapGrid, sources: List<Cell>, limit: Float): FloatArray {
    val distance = FloatArray(grid.cells.size) { Float.MAX_VALUE }
    val queue = PriorityQueue<Pair<Float, Cell>>(compareBy { it.first })
    for (source in sources) {
        distance[source.id] = 0f
        queue.add(0f to source)
    }
    while (queue.isNotEmpty()) {
        val (d, cell) = queue.poll()
        if (d > distance[cell.id]) continue
        val (cx, cy) = cell.getCenter()
        for (other in grid.neighbors(cell)) {
            if (other.height <= 0) continue
            val (ox, oy) = other.getCenter()
            val next = d + hypot(wrapDelta(ox - cx, grid.wrapWidth), oy - cy)
            if (next < distance[other.id] && next <= limit) {
                distance[other.id] = next
                queue.add(next to other)
            }
        }
    }
    return distance
}

fun wrapDelta(delta: Float, width: Float): Float =
    if (width > 0f && abs(delta) > width / 2f) delta - sign(delta) * width else delta