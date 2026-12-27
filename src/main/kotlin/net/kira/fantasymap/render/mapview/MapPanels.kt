package net.kira.fantasymap.render.mapview

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.AlertDialog
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import net.kira.fantasymap.editors.NoiseType
import net.kira.fantasymap.editors.PendingEdit
import net.kira.fantasymap.model.Biomes
import net.kira.fantasymap.model.mapgrid.Cell
import net.kira.fantasymap.model.mapgrid.MapGrid
import net.kira.fantasymap.model.pointshape.Lake
import net.kira.fantasymap.model.pointshape.River
import net.kira.fantasymap.model.society.Group
import net.kira.fantasymap.render.*
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt

private const val WATER_MIN = 10f                    // границы ползунков воды реки
private const val WATER_MAX = 100_000f

// Ползунок логарифмический: вода в реках отличается на порядки.
private fun waterToSlider(water: Float): Float = ln(water.coerceIn(WATER_MIN, WATER_MAX) / WATER_MIN) / ln(WATER_MAX / WATER_MIN)
private fun sliderToWater(value: Float): Float = WATER_MIN * (WATER_MAX / WATER_MIN).pow(value)

@Composable
fun PanelText(text: String) {
    val shape = RoundedCornerShape(4.dp)
    Text(
        text, color = standardTextColor,
        modifier = Modifier
            .clip(shape)
            .background(plateColor)
            .border(1.dp, frameColor, shape)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    )
}

@Composable
fun ErrorText(text: String) {
    val shape = RoundedCornerShape(4.dp)
    Text(
        text, color = errorTextColor,
        modifier = Modifier
            .clip(shape)
            .background(plateColor)
            .border(1.dp, errorTextColor, shape)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    )
}

@Composable
fun LayersPanel(state: MapState) {
    Column(Modifier.padding(8.dp)) {
        ParchmentButton(onClick = { state.toggleLayersPanel() }) { Text(if (state.layersOpen) "Слои ▲" else "Слои ▼", color = standardTextColor) }
        if (state.layersOpen) {
            for (row in LAYERS.entries.chunked(3)) {
                Row {
                    for (layer in row) {
                        ParchmentButton(onClick = { state.toggleLayer(layer) }) {
                            Text((if (layer in state.layers) "✓ " else "") + layer.name, color = standardTextColor)
                        }
                        Spacer(Modifier.width(4.dp))
                    }
                }
            }
        }
    }
}

private fun contextHint(cell: Cell, layers: Set<LAYERS>, grid: MapGrid): List<String> = buildList {
    for (layer in LAYERS.entries) {
        if (layer !in layers || layer.type != LAYERS_TYPE.FILL) continue
        val line = when (layer) {
            LAYERS.TECH_ERA -> if (cell.height > 0) cell.techEra?.name else null
            LAYERS.MAGIC_ERA -> if (cell.height > 0) cell.magicEra?.name else null
            LAYERS.RESOURCES -> if (cell.height > 0) {
                if (cell.resource.isEmpty()) "Ресурсов нет"
                else cell.resource.joinToString { "${grid.resources[it.resourceId].name} ${it.amount.roundToInt()}" }
            } else null
            LAYERS.POPULATION -> "Население ${cell.population}"
            LAYERS.BIOMES -> cell.biome?.name
            LAYERS.RACES -> if (cell.height > 0) groupHint(cell, grid.races.size, { it.raceId }) { grid.races[it].let { r -> "${r.outName} / ${r.inName}" } } else null
            LAYERS.CULTURES -> if (cell.height > 0) groupHint(cell, grid.cultures.size, { it.cultureId }) { grid.cultures[it].name } else null
            LAYERS.RELIGIONS -> if (cell.height > 0) groupHint(cell, grid.religions.size, { it.religionId }) { grid.religions[it].name } else null
            LAYERS.MOISTURE -> if (cell.height > 0) "Влажность %.2f".format(cell.moisture) else null
            LAYERS.HEIGHT -> "Высота ${cell.height}"
            else -> null
        }
        line?.let { add(it) }
    }
    if (isEmpty() && cell.height <= 0) add("Высота ${cell.height}")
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
        Column {
            for (line in text) PanelText(line)
        }
    }
}

@Composable
private fun BiomePanel(state: MapState) {
    Spacer(Modifier.height(4.dp))
    PanelText("Кисть: радиус ${state.brushRadius.roundToInt()}. ПКМ + перетаскивание двигает карту.")
    ParchmentSlider(
        value = state.brushRadius,
        valueRange = 3f..200f,
        onValueChange = { state.brushRadius = it },
        modifier = Modifier.width(220.dp)
    )
    for (row in Biomes.values().toList().chunked(4)) {
        Row {
            for (biome in row) {
                ParchmentButton(onClick = { state.selectBrushBiome(biome) }) {
                    Box(Modifier.size(12.dp).background(biomesColor(biome)))
                    Spacer(Modifier.width(4.dp))
                    Text((if (biome == state.brushBiome) "✓ " else "") + biome.name, color = standardTextColor)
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
            ParchmentButton(onClick = { state.keepSmallCell(currentPending) }) { Text("Оставить как есть", color = standardTextColor) }
            Spacer(Modifier.width(8.dp))
            ParchmentButton(onClick = { state.abortPending(currentPending) }) { Text("Отменить правку (Esc)", color = standardTextColor) }
        }
        currentDrag == null && currentShapeDrag == null -> {
            Row {
                ParchmentButton(onClick = { state.undoEdit() }) { Text("Отменить (Ctrl+Z)", color = standardTextColor) }
                Spacer(Modifier.width(8.dp))
                ParchmentButton(onClick = { state.redoEdit() }) { Text("Повторить (Ctrl+Y)", color = standardTextColor) }
            }
            Spacer(Modifier.height(4.dp))
            Row {
                ParchmentButton(onClick = { state.toggleAddingLake() }) { Text(if (state.addingLake) "Отмена (Esc)" else "Добавить озеро", color = standardTextColor) }
                Spacer(Modifier.width(8.dp))
                ParchmentButton(onClick = { state.toggleAddingRiver() }) { Text(if (state.addingRiver) "Отмена (Esc)" else "Добавить реку", color = standardTextColor) }
                Spacer(Modifier.width(8.dp))
                ParchmentButton(enabled = state.selectedShape != null, onClick = { state.deleteSelectedShape() }) { Text("Удалить (Delete)", color = standardTextColor) }
                Spacer(Modifier.width(8.dp))
            }
            Spacer(Modifier.height(4.dp))
            Row {
                ParchmentButton(onClick = { state.toggleBiomeMode() }) { Text(if (state.biomeMode) "Биомы: ВКЛ" else "Биомы", color = standardTextColor) }
                Spacer(Modifier.width(8.dp))
                ParchmentButton(onClick = { state.toggleGroupMode() }) { Text(if (state.groupMode) "Группы: ВКЛ" else "Группы", color = standardTextColor) }
            }
            if (state.biomeMode) BiomePanel(state)
            if (state.groupMode) GroupPanel(state)
        }
    }
}

@Composable
private fun RiverWaterSliders(state: MapState, river: River) {
    @Suppress("UNUSED_VARIABLE")
    val version = state.pendingVersion               // чтобы ползунки обновлялись, даже если параметры те же
    Spacer(Modifier.height(4.dp))
    PanelText("Вода в начале: ${river.startWater.roundToInt()}")
    ParchmentSlider(
        value = waterToSlider(river.startWater),
        onValueChange = { state.editRiverWater(river, sliderToWater(it), river.endWater) },
        onValueChangeFinished = { state.finishRiverWater(river) },
        modifier = Modifier.width(220.dp)
    )
    PanelText("Вода в конце (предел): ${river.endWater.roundToInt()}")
    ParchmentSlider(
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
        Seal(SealKind.YES) { state.applyRiverPrompt(prompt) }
        Spacer(Modifier.width(8.dp))
        Seal(SealKind.NO) { state.discardRiverPrompt(prompt) }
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
        state.groupMode -> "Выделите регион кистью, затем правьте группы. Esc — сбросить регион или выйти."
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
        shape = RoundedCornerShape(6.dp),
        backgroundColor = sealColor,
        contentColor = standardTextColor,
        modifier = Modifier.border(2.dp, frameColor, RoundedCornerShape(6.dp)),
        text = { Text("Есть несохранённые изменения. Сохранить перед открытием другой карты?") },
        confirmButton = { ParchmentButton(onClick = { state.saveAndOpen() }) { Text("Сохранить и открыть", color = standardTextColor) } },
        dismissButton = {
            Row {
                ParchmentButton(onClick = { state.openWithoutSaving() }) { Text("Не сохранять", color = standardTextColor) }
                Spacer(Modifier.width(8.dp))
                ParchmentButton(onClick = { state.cancelOpen() }) { Text("Отмена", color = standardTextColor) }
            }
        }
    )
}

@Composable
fun ClosePrompt(state: MapState, onCancelClose: () -> Unit, onExit: () -> Unit) {
    AlertDialog(
        onDismissRequest = { state.cancelClose(onCancelClose) },
        shape = RoundedCornerShape(6.dp),
        backgroundColor = sealColor,
        contentColor = standardTextColor,
        modifier = Modifier.border(2.dp, frameColor, RoundedCornerShape(6.dp)),
        text = { Text("Есть несохранённые изменения. Сохранить перед выходом?") },
        confirmButton = { ParchmentButton(onClick = { state.saveAndExit(onExit, onCancelClose) }) { Text("Сохранить и выйти", color = standardTextColor) } },
        dismissButton = {
            Row {
                ParchmentButton(onClick = onExit) { Text("Не сохранять", color = standardTextColor) }
                Spacer(Modifier.width(8.dp))
                ParchmentButton(onClick = { state.cancelClose(onCancelClose) }) { Text("Отмена", color = standardTextColor) }
            }
        }
    )
}

@Composable
fun MenuPrompt(state: MapState) {
    AlertDialog(
        onDismissRequest = { state.cancelMenu() },
        shape = RoundedCornerShape(6.dp),
        backgroundColor = sealColor,
        contentColor = standardTextColor,
        modifier = Modifier.border(2.dp, frameColor, RoundedCornerShape(6.dp)),
        text = { Text("Есть несохранённые изменения. Сохранить перед выходом в меню?") },
        confirmButton = { ParchmentButton(onClick = { state.saveAndToMenu() }) { Text("Сохранить и выйти", color = standardTextColor) } },
        dismissButton = {
            Row {
                ParchmentButton(onClick = { state.toMenuWithoutSaving() }) { Text("Не сохранять", color = standardTextColor) }
                Spacer(Modifier.width(8.dp))
                ParchmentButton(onClick = { state.cancelMenu() }) { Text("Отмена", color = standardTextColor) }
            }
        }
    )
}

@Composable
fun InfoPanel(state: MapState) {
    Column(Modifier.padding(8.dp)) {
        Row {
            for (field in GroupField.entries) {
                ParchmentButton(onClick = { state.toggleList(field) }) {
                    Text((if (state.listKind == field) "✓ " else "") + field.title, color = standardTextColor)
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
            ParchmentButton(onClick = { state.toggleField(field) }) {
                Text((if (field in state.infoFields) "✓ " else "") + field.title, color = standardTextColor)
            }
            Spacer(Modifier.width(4.dp))
        }
    }
    for (line in groupLines(state.grid, cell, state.infoFields)) PanelText(line)
}

@Composable
fun GroupPanel(state: MapState) {
    val grid = state.grid
    Spacer(Modifier.height(4.dp))
    PanelText("Кисть: радиус ${state.brushRadius.roundToInt()}. Регион: ${state.regionCells.size} клеток, " +
            "население ${state.regionCells.sumOf { it.population.toLong() }}")
    ParchmentSlider(
        value = state.brushRadius,
        valueRange = 3f..200f,
        onValueChange = { state.brushRadius = it },
        modifier = Modifier.width(220.dp)
    )

    state.regionRows.forEachIndexed { index, row ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            PanelText(
                "${nameOf(grid, GroupField.RACE, row.raceId)} / ${nameOf(grid, GroupField.CULTURE, row.cultureId)} / " +
                        "${nameOf(grid, GroupField.RELIGION, row.religionId)} — ${row.share.roundToInt()}%"
            )
            Spacer(Modifier.width(4.dp))
            ParchmentButton(onClick = { state.removeRow(index) }) { Text("✕", color = standardTextColor) }
        }
        ParchmentSlider(
            value = row.share.coerceIn(0f, 100f),
            valueRange = 0f..100f,
            onValueChange = { state.setRowPercent(index, it) },
            modifier = Modifier.width(260.dp)
        )
    }
    if (state.regionCells.isNotEmpty()) {
        if (state.regionRows.isNotEmpty()) {
            PanelText("Сумма: ${state.regionRows.sumOf { it.share.toDouble() }.roundToInt()}% (при применении приводится к 100%)")
        } else {
            PanelText("Групп нет. Добавьте новую.")
        }

        PanelText("Новая группа:")
        IdChoice("Раса", grid.races.map { it.outName }, state.newRaceId) { state.newRaceId = it }
        IdChoice("Культура", grid.cultures.map { it.name }, state.newCultureId) { state.newCultureId = it }
        IdChoice("Религия", grid.religions.map { it.name }, state.newReligionId) { state.newReligionId = it }
        ParchmentButton(onClick = { state.addRow() }) { Text("Добавить группу", color = standardTextColor) }

        Spacer(Modifier.height(4.dp))
        PanelText("Шум:")
        Row {
            for (type in NoiseType.entries) {
                ParchmentButton(onClick = { state.noiseType = type }) {
                    Text((if (type == state.noiseType) "✓ " else "") + type.title, color = standardTextColor)
                }
                Spacer(Modifier.width(4.dp))
            }
        }
        PanelText("Сила шума: ${(state.noiseAmplitude * 100).roundToInt()}%")
        ParchmentSlider(
            value = state.noiseAmplitude,
            onValueChange = { state.noiseAmplitude = it },
            modifier = Modifier.width(220.dp)
        )
        Row {
            ParchmentButton(enabled = state.regionRows.isNotEmpty(), onClick = { state.applyGroups() }) { Text("Применить", color = standardTextColor) }
            Spacer(Modifier.width(8.dp))
            ParchmentButton(onClick = { state.resetRegion() }) { Text("Сбросить регион", color = standardTextColor) }
        }
    }
}

// Выбор одного id из списка: ряды кнопок по 5.
@Composable
private fun IdChoice(title: String, names: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    PanelText(title)
    for (row in names.withIndex().toList().chunked(5)) {
        Row {
            for ((id, name) in row) {
                ParchmentButton(onClick = { onSelect(id) }) { Text((if (id == selected) "✓ " else "") + name, color = standardTextColor) }
                Spacer(Modifier.width(4.dp))
            }
        }
    }
}