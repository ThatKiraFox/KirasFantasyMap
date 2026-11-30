package net.kira.fantasymap.render

import androidx.compose.ui.graphics.Color
import net.kira.fantasymap.model.mapgrid.Cell
import net.kira.fantasymap.model.society.Group

val noGroupColor = Color(0xFF2B2B2B)

class Dominant(val id: Int, val share: Float)

// Какая раса (культура, религия) в клетке самая многочисленная. selector достаёт id из группы. null: никого нет.
fun dominant(cell: Cell, count: Int, selector: (Group) -> Int): Dominant? {
    if (cell.population <= 0 || count <= 0) return null
    val people = IntArray(count)
    for (group in cell.groups) {
        val id = selector(group)
        if (id in 0 until count) people[id] += group.population
    }
    var best = -1
    for (id in 0 until count) if (people[id] > 0 && (best < 0 || people[id] > people[best])) best = id
    return if (best < 0) null else Dominant(best, people[best].toFloat() / cell.population)
}

// Соседние id получают сильно разные оттенки (шаг золотого угла).
fun idColor(id: Int): Color = Color.hsv((id * 137.508f) % 360f, 0.65f, 0.85f)

fun groupColor(cell: Cell, count: Int, selector: (Group) -> Int): Color =
    dominant(cell, count, selector)?.let { idColor(it.id) } ?: noGroupColor