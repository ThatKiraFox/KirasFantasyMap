package net.kira.fantasymap.generation.general

import net.kira.fantasymap.model.mapgrid.Cell
import net.kira.fantasymap.model.mapgrid.MapGrid
import net.kira.fantasymap.util.wrapDelta
import kotlin.math.abs
import kotlin.math.hypot

fun slope(grid: MapGrid, cell: Cell): Float {
    val (cx, cy) = cell.getCenter()
    var sum = 0f
    var n = 0
    for (other in grid.neighbors(cell)) {                                  // было: for (edge in cell.edges) + edge.otherCell(cell)
        if (other.height <= 0) continue            // воду не считаем, иначе у берега уклон огромный
        val (ox, oy) = other.getCenter()
        val distance = hypot(wrapDelta(ox - cx, grid.wrapWidth), oy - cy)  // было: ox - cx
        if (distance <= 0f) continue
        sum += abs(other.height - cell.height) / distance
        n++
    }
    return if (n > 0) sum / n * coefficient else 0f
}