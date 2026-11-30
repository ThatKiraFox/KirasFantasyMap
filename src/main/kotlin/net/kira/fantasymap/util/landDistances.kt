package net.kira.fantasymap.util

import net.kira.fantasymap.model.mapgrid.Cell
import net.kira.fantasymap.model.mapgrid.MapGrid
import java.util.PriorityQueue
import kotlin.math.hypot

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
        for (edge in cell.edges) {
            val other = edge.otherCell(cell) ?: continue
            if (other.isRemoved || other.height <= 0) continue
            val (ox, oy) = other.getCenter()
            val next = d + hypot(ox - cx, oy - cy)
            if (next < distance[other.id] && next <= limit) {
                distance[other.id] = next
                queue.add(next to other)
            }
        }
    }
    return distance
}