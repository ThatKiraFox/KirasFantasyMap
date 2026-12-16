package net.kira.fantasymap.render

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import net.kira.fantasymap.model.mapgrid.Cell
import net.kira.fantasymap.model.mapgrid.MapGrid
import net.kira.fantasymap.model.resourses.Resource

const val RESOURCE_ICON_PIXELS = 24
const val RESOURCE_ICONS_MIN_LEVEL = 6

// WIP: иконок пока нет. Когда появятся, достаточно вернуть здесь картинку ресурса.
fun resourceIcon(resource: Resource): ImageBitmap? = null

fun topResourceId(cell: Cell): Int? = cell.resource.maxByOrNull { it.amount }?.resourceId

fun resourceColor(cell: Cell): Color = topResourceId(cell)?.let { idColor(it) } ?: noGroupColor