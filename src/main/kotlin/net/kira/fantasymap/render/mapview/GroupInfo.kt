package net.kira.fantasymap.render.mapview

import net.kira.fantasymap.model.mapgrid.Cell
import net.kira.fantasymap.model.mapgrid.MapGrid
import net.kira.fantasymap.model.society.Group
import kotlin.math.roundToInt

// Что можно показывать в группах клетки. idOf достаёт id нужного вида из группы.
enum class GroupField(val title: String, val idOf: (Group) -> Int) {
    RACE("Расы", { it.raceId }),
    CULTURE("Культуры", { it.cultureId }),
    RELIGION("Религии", { it.religionId })
}

class EntityRow(val id: Int, val text: String)

fun nameOf(grid: MapGrid, field: GroupField, id: Int): String = when (field) {
    GroupField.RACE -> grid.races.getOrNull(id)?.let { "${it.outName} / ${it.inName}" }
    GroupField.CULTURE -> grid.cultures.getOrNull(id)?.name
    GroupField.RELIGION -> grid.religions.getOrNull(id)?.name
} ?: "—"

private fun details(grid: MapGrid, field: GroupField, id: Int): String = when (field) {
    GroupField.RACE -> grid.races.getOrNull(id)?.let { ", живёт ${it.lifespan} лет" }
    GroupField.CULTURE -> grid.cultures.getOrNull(id)?.let { ", ${it.settlementPattern.name}" }
    GroupField.RELIGION -> grid.religions.getOrNull(id)?.let { ", ${it.type.name}, ${it.form.name}, ${it.god}" }
} ?: ""

// Список рас (культур, религий) с долей всего населения карты.
fun entityRows(grid: MapGrid, field: GroupField): List<EntityRow> {
    val count = when (field) {
        GroupField.RACE -> grid.races.size
        GroupField.CULTURE -> grid.cultures.size
        GroupField.RELIGION -> grid.religions.size
    }
    val people = LongArray(count)
    var total = 0L
    for (cell in grid.cells) {
        if (cell.isRemoved) continue
        for (group in cell.groups) {
            val id = field.idOf(group)
            if (id in 0 until count) people[id] += group.population
            total += group.population
        }
    }
    return (0 until count).map { id ->
        val share = if (total > 0) people[id] * 100.0 / total else 0.0
        EntityRow(id, "${nameOf(grid, field, id)}${details(grid, field, id)} — ${share.roundToInt()}%")
    }
}

// Группы клетки, объединённые по выбранным видам: например только расы, или раса + культура.
fun groupLines(grid: MapGrid, cell: Cell, fields: Set<GroupField>): List<String> {
    if (cell.population <= 0) return listOf("Никого")
    val chosen = GroupField.entries.filter { it in fields }
    val totals = LinkedHashMap<List<Int>, Int>()
    for (group in cell.groups) {
        val key = chosen.map { it.idOf(group) }
        totals[key] = (totals[key] ?: 0) + group.population
    }
    return totals.entries.sortedByDescending { it.value }.map { entry ->
        val names = chosen.mapIndexed { i, field -> nameOf(grid, field, entry.key[i]) }
        val text = if (names.isEmpty()) "Все" else names.joinToString(" / ")
        "$text — ${(entry.value * 100f / cell.population).roundToInt()}% (${entry.value})"
    }
}