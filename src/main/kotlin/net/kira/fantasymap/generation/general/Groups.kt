package net.kira.fantasymap.generation.general

import net.kira.fantasymap.generation.society.GROUP_MIN_SHARE
import net.kira.fantasymap.model.mapgrid.Cell
import net.kira.fantasymap.model.society.Group
import net.kira.fantasymap.model.society.GroupShare

fun setGroups(cell: Cell, shares: List<GroupShare>) {
    cell.groups.clear()
    if (cell.population <= 0 || shares.isEmpty()) return
    val total = shares.sumOf { it.share.toDouble() }.toFloat()
    if (total <= 0f) return
    val sorted = shares
        .map { GroupShare(it.raceId, it.cultureId, it.religionId, it.share / total) }
        .sortedByDescending { it.share }
    val biggest = sorted[0]
    val kept = sorted.filter { it === biggest || it.share >= GROUP_MIN_SHARE }
    biggest.share += sorted.filter { it !in kept }.sumOf { it.share.toDouble() }.toFloat()

    var left = cell.population
    for (share in kept) {
        if (share === biggest) continue
        val people = (share.share * cell.population).toInt()
        cell.groups.add(Group(share.raceId, share.cultureId, share.religionId, people))
        left -= people
    }
    cell.groups.add(0, Group(biggest.raceId, biggest.cultureId, biggest.religionId, left))
}