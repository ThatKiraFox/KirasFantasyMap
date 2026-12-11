package net.kira.fantasymap.editors

import net.kira.fantasymap.generation.general.setGroups
import net.kira.fantasymap.model.mapgrid.Cell
import net.kira.fantasymap.model.society.GroupShare
import kotlin.math.hypot
import kotlin.random.Random

enum class NoiseType(val title: String) {
    NORMAL("Обычный"),                   // одинаковое отклонение во всех клетках
    RADIAL("Радиальный"),                // чем дальше от центра региона, тем сильнее
    INVERSE_RADIAL("Обратный радиальный"),   // чем ближе к центру, тем сильнее
    RANDOM("Случайный")                  // у каждой клетки своё случайное отклонение
}

// Общие проценты групп региона, взвешенные по населению клеток. Сумма 100.
fun regionShares(cells: List<Cell>): List<GroupShare> {
    val people = LinkedHashMap<Triple<Int, Int, Int>, Long>()
    var total = 0L
    for (cell in cells) for (group in cell.groups) {
        val key = Triple(group.raceId, group.cultureId, group.religionId)
        people[key] = (people[key] ?: 0L) + group.population
        total += group.population
    }
    if (total <= 0L) return emptyList()
    return people.entries.sortedByDescending { it.value }
        .map { GroupShare(it.key.first, it.key.second, it.key.third, it.value * 100f / total) }
}

// Применяет заданные проценты к каждой клетке региона. Результат зависит только от аргументов,
// поэтому при загрузке сохранения правка воспроизводится точно.
// amplitude: максимальный сдвиг процента группы, в долях (0..1).
fun applyGroupEdit(cells: List<Cell>, shares: List<GroupShare>, noise: NoiseType, amplitude: Float, seed: Long) {
    if (cells.isEmpty() || shares.isEmpty()) return
    val ordered = cells.sortedBy { it.id }                       // порядок важен для случайного шума
    val random = Random(seed)
    val directions = FloatArray(shares.size) { random.nextFloat() * 2f - 1f }   // в какую сторону сдвигается группа

    var centerX = 0f
    var centerY = 0f
    for (cell in ordered) { val (x, y) = cell.getCenter(); centerX += x; centerY += y }
    centerX /= ordered.size
    centerY /= ordered.size
    var radius = 0f
    for (cell in ordered) { val (x, y) = cell.getCenter(); radius = maxOf(radius, hypot(x - centerX, y - centerY)) }
    if (radius <= 0f) radius = 1f

    for (cell in ordered) {
        val (x, y) = cell.getCenter()
        val distance = hypot(x - centerX, y - centerY) / radius
        val factor = when (noise) {
            NoiseType.NORMAL -> 1f
            NoiseType.RADIAL -> distance
            NoiseType.INVERSE_RADIAL -> 1f - distance
            NoiseType.RANDOM -> 1f
        }
        val shifted = shares.mapIndexed { i, s ->
            val offset = if (noise == NoiseType.RANDOM) amplitude * (random.nextFloat() * 2f - 1f)
            else amplitude * factor * directions[i]
            GroupShare(s.raceId, s.cultureId, s.religionId, (s.share / 100f + offset).coerceAtLeast(0f))
        }
        // Если шум обнулил все группы, берём заданные проценты без шума.
        setGroups(cell, if (shifted.any { it.share > 0f }) shifted else shares.map {
            GroupShare(it.raceId, it.cultureId, it.religionId, it.share)
        })
    }
}