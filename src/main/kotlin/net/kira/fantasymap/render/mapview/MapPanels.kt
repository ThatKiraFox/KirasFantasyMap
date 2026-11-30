package net.kira.fantasymap.render.mapview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.AlertDialog
import androidx.compose.material.Button
import androidx.compose.material.Slider
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import net.kira.fantasymap.editors.PendingEdit
import net.kira.fantasymap.model.Biomes
import net.kira.fantasymap.model.mapgrid.Cell
import net.kira.fantasymap.model.mapgrid.MapGrid
import net.kira.fantasymap.model.pointshape.Lake
import net.kira.fantasymap.model.pointshape.River
import net.kira.fantasymap.model.society.Group
import net.kira.fantasymap.render.LAYERS
import net.kira.fantasymap.render.biomesColor
import net.kira.fantasymap.render.dominant
import net.kira.fantasymap.render.errorTextBackground
import net.kira.fantasymap.render.errorTextColor
import net.kira.fantasymap.render.idColor
import net.kira.fantasymap.render.mapview.groupHint
import net.kira.fantasymap.render.standardTextBackground
import net.kira.fantasymap.render.standardTextColor
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.text.iterator

private const val WATER_MIN = 10f                    // границы ползунков воды реки
private const val WATER_MAX = 100_000f

// Ползунок логарифмический: вода в реках отличается на порядки.
private fun waterToSlider(water: Float): Float = ln(water.coerceIn(WATER_MIN, WATER_MAX) / WATER_MIN) / ln(WATER_MAX / WATER_MIN)
private fun sliderToWater(value: Float): Float = WATER_MIN * (WATER_MAX / WATER_MIN).pow(value)

@Composable
fun PanelText(text: String) {
    Text(text, color = standardTextColor, modifier = Modifier.background(standardTextBackground).padding(4.dp))
}

@Composable
fun ErrorText(text: String) {
    Text(text, color = errorTextColor, modifier = Modifier.background(errorTextBackground).padding(4.dp))
}

@Composable
fun LayersPanel(state: MapState) {
    Column(Modifier.padding(8.dp)) {
        Button(onClick = { state.toggleLayersPanel() }) { Text(if (state.layersOpen) "Слои ▲" else "Слои ▼") }
        if (state.layersOpen) {
            for (row in LAYERS.entries.chunked(3)) {
                Row {
                    for (layer in row) {
                        Button(onClick = { state.toggleLayer(layer) }) {
                            Text((if (layer in state.layers) "✓ " else "") + layer.name)
                        }
                        Spacer(Modifier.width(4.dp))
                    }
                }
            }
        }
    }
}

private fun contextHint(cell: Cell, layers: Set<LAYERS>, grid: MapGrid): String? = when {
    LAYERS.POPULATION in layers -> "Население ${cell.population}"
    cell.height > 0 && LAYERS.RACES in layers ->
        groupHint(cell, grid.races.size, { it.raceId }) { grid.races[it].let { r -> "${r.outName} / ${r.inName}" } }
    cell.height > 0 && LAYERS.CULTURES in layers ->
        groupHint(cell, grid.cultures.size, { it.cultureId }) { grid.cultures[it].name }
    cell.height > 0 && LAYERS.RELIGIONS in layers ->
        groupHint(cell, grid.religions.size, { it.religionId }) { grid.religions[it].name }
    LAYERS.BIOMES in layers -> cell.biome?.name
    cell.height <= 0 -> "Высота ${cell.height}"
    LAYERS.MOISTURE in layers -> "Влажность %.2f".format(cell.moisture)
    LAYERS.HEIGHT in layers -> "Высота ${cell.height}"
    else -> null
}

private fun groupHint(cell: Cell, count: Int, selector: (Group) -> Int, name: (Int) -> String): String? {
    val top = dominant(cell, count, selector) ?: return "Никого"
    return "${name(top.id)}, ${(top.share * 100).roundToInt()}%"
}

@Composable
fun ContextHint(state: MapState) {
    if (LAYERS.CONTEXT_HINT !in state.layers) return
    val cell = state.hoverCell ?: return
    val text = contextHint(cell, state.layers, state.grid) ?: return
    val position = state.hoverPosition
    Box(Modifier.offset { IntOffset(position.x.roundToInt() + 16, position.y.roundToInt() + 16) }) {
        PanelText(text)
    }
}

@Composable
private fun BiomePanel(state: MapState) {
    Spacer(Modifier.height(4.dp))
    PanelText("Кисть: радиус ${state.brushRadius.roundToInt()}. ПКМ + перетаскивание двигает карту.")
    Slider(
        value = state.brushRadius,
        valueRange = 3f..200f,
        onValueChange = { state.brushRadius = it },
        modifier = Modifier.width(220.dp)
    )
    for (row in Biomes.values().toList().chunked(4)) {
        Row {
            for (biome in row) {
                Button(onClick = { state.selectBrushBiome(biome) }) {
                    Box(Modifier.size(12.dp).background(biomesColor(biome)))
                    Spacer(Modifier.width(4.dp))
                    Text((if (biome == state.brushBiome) "✓ " else "") + biome.name)
                }
                Spacer(Modifier.width(4.dp))
            }
        }
    }
}

@Composable
fun EditPanel(state: MapState) {
    @Suppress("UNUSED_VARIABLE")
    val version = state.pendingVersion               // чтобы текст обновлялся после каждого решения
    val currentDrag = state.drag
    val currentShapeDrag = state.shapeDrag
    val currentPending = state.pending
    val shape = state.selectedShape
    val prompt = state.riverPrompt

    PanelText(hintText(state))

    val selectedRiver = shape as? River
    if (selectedRiver != null && prompt == null && currentPending == null && currentDrag == null && currentShapeDrag == null) {
        RiverWaterSliders(state, selectedRiver)
    }

    Spacer(Modifier.height(4.dp))
    when {
        prompt != null -> RiverPromptButtons(state, prompt)
        currentPending != null -> Row {
            Button(onClick = { state.keepSmallCell(currentPending) }) { Text("Оставить как есть") }
            Spacer(Modifier.width(8.dp))
            Button(onClick = { state.abortPending(currentPending) }) { Text("Отменить правку (Esc)") }
        }
        currentDrag == null && currentShapeDrag == null -> {
            Row {
                Button(onClick = { state.undoEdit() }) { Text("Отменить (Ctrl+Z)") }
                Spacer(Modifier.width(8.dp))
                Button(onClick = { state.redoEdit() }) { Text("Повторить (Ctrl+Y)") }
            }
            Spacer(Modifier.height(4.dp))
            Row {
                Button(onClick = { state.toggleAddingLake() }) { Text(if (state.addingLake) "Отмена (Esc)" else "Добавить озеро") }
                Spacer(Modifier.width(8.dp))
                Button(onClick = { state.toggleAddingRiver() }) { Text(if (state.addingRiver) "Отмена (Esc)" else "Добавить реку") }
                Spacer(Modifier.width(8.dp))
                Button(enabled = state.selectedShape != null, onClick = { state.deleteSelectedShape() }) { Text("Удалить (Delete)") }
                Spacer(Modifier.width(8.dp))
                Button(onClick = { state.toggleBiomeMode() }) { Text(if (state.biomeMode) "Биомы: ВКЛ" else "Биомы") }
            }
            if (state.biomeMode) BiomePanel(state)
        }
    }
}

@Composable
private fun RiverWaterSliders(state: MapState, river: River) {
    Spacer(Modifier.height(4.dp))
    PanelText("Вода в начале: ${river.startWater.roundToInt()}")
    Slider(
        value = waterToSlider(river.startWater),
        onValueChange = { state.editRiverWater(river, sliderToWater(it), river.endWater) },
        onValueChangeFinished = { state.finishRiverWater(river) },
        modifier = Modifier.width(220.dp)
    )
    PanelText("Вода в конце (предел): ${river.endWater.roundToInt()}")
    Slider(
        value = waterToSlider(river.endWater),
        onValueChange = { state.editRiverWater(river, river.startWater, sliderToWater(it)) },
        onValueChangeFinished = { state.finishRiverWater(river) },
        modifier = Modifier.width(220.dp)
    )
}

@Composable
private fun RiverPromptButtons(state: MapState, prompt: River) {
    val question = when {
        prompt !in state.grid.rivers -> "Река удалена. Вернуть клеткам прежний вид?"
        prompt.cutPoints == null -> "Новая река. Прорезать по ней клетки?"
        else -> "Линия реки изменилась. Перерезать клетки по новой линии?"
    }
    PanelText(question)
    Row {
        Button(onClick = { state.applyRiverPrompt(prompt) }) { Text("Применить") }
        Spacer(Modifier.width(8.dp))
        Button(onClick = { state.discardRiverPrompt(prompt) }) { Text("Отменить правки") }
    }
}

private fun hintText(state: MapState): String {
    val currentDrag = state.drag
    val currentPending = state.pending
    val cell = state.selectedCell
    val shape = state.selectedShape
    val zoomedIn = state.camera.scale >= (CURVE_HANDLES_MIN_SCALE)
    return when {
        state.riverPrompt != null -> "Примените изменения реки к клеткам или отмените их."
        state.biomeMode -> "Выберите биом и красьте клетки. Esc — выйти."
        currentPending != null -> pendingHint(currentPending, state.averageCellArea)
        state.addingLake -> "Кликните по карте, где поставить озеро. Esc — отмена."
        state.addingRiver -> "Кликните по карте, где поставить реку. Esc — отмена."
        currentDrag != null && !currentDrag.isValid -> "Здесь нельзя: ${currentDrag.problem}. Отпустите, чтобы отменить."
        currentDrag != null -> "Отпустите, чтобы применить. Esc — отмена."
        state.shapeDrag != null -> "Отпустите, чтобы применить. Esc — отмена."
        shape is Lake -> "Озеро. Потяните точку, чтобы изменить форму."
        shape is River -> "Река. Потяните точку, чтобы изменить течение. Клик по линии добавляет точку, ПКМ по точке удаляет её."
        cell == null -> "Кликните по клетке, озеру или реке, чтобы выбрать"
        else -> "Клетка №${cell.id}, высота ${cell.height}. Белые точки основные (общие с соседними клетками), " +
                (if (zoomedIn) "зелёные точки кривой границы. " else "чтобы увидеть точки кривых, приблизьте карту. ") +
                "Потяните точку, чтобы переместить её."
    }
}

private fun pendingHint(pending: PendingEdit, averageCellArea: Float): String {
    val small = pending.smallCell ?: return ""
    val percent = (small.area() / averageCellArea * 100f).roundToInt()
    return if (pending.plans.isEmpty()) {
        "Клетка №${small.id} стала слишком маленькой ($percent% от средней), объединить её не с чем. " +
                "Оставьте как есть или отмените правку."
    } else {
        "Клетка №${small.id} стала слишком маленькой ($percent% от средней). " +
                "Кликните по подсвеченной соседней клетке, чтобы объединить с ней, или оставьте как есть."
    }
}

@Composable
fun OpenPrompt(state: MapState) {
    AlertDialog(
        onDismissRequest = { state.cancelOpen() },
        text = { Text("Есть несохранённые изменения. Сохранить перед открытием другой карты?") },
        confirmButton = { Button(onClick = { state.saveAndOpen() }) { Text("Сохранить и открыть") } },
        dismissButton = {
            Row {
                Button(onClick = { state.openWithoutSaving() }) { Text("Не сохранять") }
                Spacer(Modifier.width(8.dp))
                Button(onClick = { state.cancelOpen() }) { Text("Отмена") }
            }
        }
    )
}

@Composable
fun ClosePrompt(state: MapState, onCancelClose: () -> Unit, onExit: () -> Unit) {
    AlertDialog(
        onDismissRequest = { state.cancelClose(onCancelClose) },
        text = { Text("Есть несохранённые изменения. Сохранить перед выходом?") },
        confirmButton = { Button(onClick = { state.saveAndExit(onExit, onCancelClose) }) { Text("Сохранить и выйти") } },
        dismissButton = {
            Row {
                Button(onClick = onExit) { Text("Не сохранять") }
                Spacer(Modifier.width(8.dp))
                Button(onClick = { state.cancelClose(onCancelClose) }) { Text("Отмена") }
            }
        }
    )
}

@Composable
fun MenuPrompt(state: MapState) {
    AlertDialog(
        onDismissRequest = { state.cancelMenu() },
        text = { Text("Есть несохранённые изменения. Сохранить перед выходом в меню?") },
        confirmButton = { Button(onClick = { state.saveAndToMenu() }) { Text("Сохранить и выйти") } },
        dismissButton = {
            Row {
                Button(onClick = { state.toMenuWithoutSaving() }) { Text("Не сохранять") }
                Spacer(Modifier.width(8.dp))
                Button(onClick = { state.cancelMenu() }) { Text("Отмена") }
            }
        }
    )
}

@Composable
fun InfoPanel(state: MapState) {
    Column(Modifier.padding(8.dp)) {
        Row {
            for (field in GroupField.entries) {
                Button(onClick = { state.toggleList(field) }) {
                    Text((if (state.listKind == field) "✓ " else "") + field.title)
                }
                Spacer(Modifier.width(4.dp))
            }
        }
        state.listKind?.let { EntityList(state, it) }
        state.infoTarget?.let { CellGroups(state, it) }
    }
}

@Composable
private fun EntityList(state: MapState, field: GroupField) {
    val rows = remember(field) { entityRows(state.grid, field) }
    for (row in rows) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(12.dp).background(idColor(row.id)))
            Spacer(Modifier.width(4.dp))
            PanelText(row.text)
        }
    }
}

@Composable
private fun CellGroups(state: MapState, cell: Cell) {
    Spacer(Modifier.height(4.dp))
    PanelText("Клетка №${cell.id}, население ${cell.population}")
    Row {
        for (field in GroupField.entries) {
            Button(onClick = { state.toggleField(field) }) {
                Text((if (field in state.infoFields) "✓ " else "") + field.title)
            }
            Spacer(Modifier.width(4.dp))
        }
    }
    for (line in groupLines(state.grid, cell, state.infoFields)) PanelText(line)
}