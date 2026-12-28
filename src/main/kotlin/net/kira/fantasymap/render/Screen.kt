package net.kira.fantasymap.render

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import net.kira.fantasymap.generation.general.ReliefPreset
import net.kira.fantasymap.model.AppSettings
import net.kira.fantasymap.model.GenerationParams
import net.kira.fantasymap.model.MagicEra
import net.kira.fantasymap.model.TechEra
import net.kira.fantasymap.render.mapview.ErrorText
import net.kira.fantasymap.render.mapview.PanelText
import kotlin.math.roundToInt
import kotlin.random.Random

private enum class SettingsSection(val title: String) { GENERATION("Генерация"), APP("Приложение") }

@Composable
fun MainScreen(error: String?, onNew: () -> Unit, onOpen: () -> Unit, onExit: () -> Unit, onSettings: () -> Unit) {
    Column(
        Modifier.fillMaxSize().table(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TitleText("Kira's Fantasy Map", size = 36.sp)
        Spacer(Modifier.height(24.dp))
        ParchmentButton(onClick = onNew, modifier = Modifier.width(220.dp)) { Text("Новая карта", color = standardTextColor) }
        Spacer(Modifier.height(14.dp))
        ParchmentButton(onClick = onOpen, modifier = Modifier.width(220.dp)) { Text("Открыть", color = standardTextColor) }
        Spacer(Modifier.height(14.dp))
        ParchmentButton(onClick = onSettings, modifier = Modifier.width(220.dp)) { Text("Настройки", color = standardTextColor) }
        Spacer(Modifier.height(14.dp))
        ParchmentButton(onClick = onExit, modifier = Modifier.width(220.dp)) { Text("Выход", color = standardTextColor) }
        error?.let {
            Spacer(Modifier.height(16.dp))
            ErrorText(it)
        }
    }
}

@Composable
fun LoadingScreen(text: String) {
    Column(
        Modifier.fillMaxSize().table(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(color = goldColor)
        Spacer(Modifier.height(16.dp))
        PanelText(text)
    }
}

@Composable
fun SettingsScreen(current: GenerationParams, appSettings: AppSettings,
                   onApply: (GenerationParams, AppSettings) -> Unit, onBack: () -> Unit) {
    var tab by remember { mutableStateOf(0) }

    var width by remember { mutableStateOf(current.worldWidth.toString()) }
    var height by remember { mutableStateOf(current.worldHeight.toString()) }
    var maxHeight by remember { mutableStateOf(current.maxHeight.toString()) }
    var latitudeFrom by remember { mutableStateOf(current.latitudeFrom.toString()) }
    var latitudeTo by remember { mutableStateOf(current.latitudeTo.toString()) }
    var cellCount by remember { mutableStateOf(current.cellCount.coerceIn(10_000, 300_000)) }
    var seed by remember { mutableStateOf(current.seed.toString()) }
    var fraction by remember { mutableStateOf(current.fraction) }
    var subTab by remember { mutableStateOf(0) }
    var equatorTemperature by remember { mutableStateOf(current.equatorTemperature.toString()) }
    var northPoleTemperature by remember { mutableStateOf(current.northPoleTemperature.toString()) }
    var southPoleTemperature by remember { mutableStateOf(current.southPoleTemperature.toString()) }
    var lapseRate by remember { mutableStateOf(current.lapseRate.toString()) }
    var humidity by remember { mutableStateOf(current.humidity.toString()) }
    var lakeMinMoisture by remember { mutableStateOf(current.lakeMinMoisture) }
    var riverThreshold by remember { mutableStateOf(current.riverThreshold.toString()) }
    var baseFrequency by remember { mutableStateOf(current.baseFrequency) }
    var heightPower by remember { mutableStateOf(current.heightPower) }
    var merkatorProjection by remember { mutableStateOf(current.mercatorProjection) }
    var section by remember { mutableStateOf(SettingsSection.GENERATION) }
    var curveIterations by remember { mutableStateOf(current.curveIterations) }
    var curveDisplacement by remember { mutableStateOf(current.curveDisplacement) }
    var autosaveMinutes by remember { mutableStateOf(appSettings.autosaveMinutes) }
    var curvesMinLevel by remember { mutableStateOf(appSettings.curvesMinLevel) }
    var reliefPreset by remember { mutableStateOf(current.reliefPreset) }
    var planet by remember { mutableStateOf(current.planet) }
    var maxTechEra by remember { mutableStateOf(current.maxTechEra) }
    var maxMagicEra by remember { mutableStateOf(current.maxMagicEra) }
    var eraMod by remember { mutableStateOf(current.eraMod) }

    val params = run {
        val w = width.toFloatOrNull()
        val h = height.toFloatOrNull()
        val m = maxHeight.toIntOrNull()
        val lf = latitudeFrom.toFloatOrNull()
        val lt = latitudeTo.toFloatOrNull()
        val et = equatorTemperature.toFloatOrNull()
        val nt = northPoleTemperature.toFloatOrNull()
        val st = southPoleTemperature.toFloatOrNull()
        val lr = lapseRate.toFloatOrNull()
        val s = seed.toLongOrNull()
        val hum = humidity.toFloatOrNull()
        val rt = riverThreshold.toFloatOrNull()
        val bf = baseFrequency
        val hp = heightPower
        val mp = merkatorProjection
        val ci = curveIterations
        val cd = curveDisplacement
        val rp = reliefPreset
        val pla = planet
        val te = maxTechEra
        val me = maxMagicEra
        val em = eraMod
        if (w != null && h != null && m != null && lf != null && lt != null && s != null &&
            w > 0 && h > 0 && m > 0 && lf >= -90 && lt <= 90 && lf < lt && et != null && nt != null && st != null &&
            lr != null && hum != null && rt !=null)
            GenerationParams(w, h, cellCount, s, m, fraction,
                lf, lt, et, nt, st, lr, hum,
                lakeMinMoisture, rt, bf, hp, mp, ci, cd,
                rp, pla, te, me, em)
        else null
    }

    Column(
        Modifier.fillMaxSize().table(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TitleText("Настройки")
        Spacer(Modifier.height(12.dp))
        Row {
            for (s in SettingsSection.entries) {
                ParchmentButton(onClick = { section = s }) { Text((if (s == section) "✓ " else "") + s.title, color = standardTextColor) }
                Spacer(Modifier.width(26.dp))
            }
        }
        Spacer(Modifier.height(12.dp))
        if (section == SettingsSection.GENERATION) {
            TabRow(
                selectedTabIndex = tab,
                backgroundColor = plateColor,
                contentColor = goldColor,
                modifier = Modifier.width(400.dp)
            ) {
                PlateTab(selected = tab == 0, onClick = { tab = 0 }, "Обычные")
                PlateTab(selected = tab == 1, onClick = { tab = 1 }, "Расширенные")
            }
            Spacer(Modifier.height(12.dp))
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally) {
                if (tab == 0) {
                    Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        ParamField("Сид", seed) { seed = it }
                        Spacer(Modifier.width(16.dp))
                        ParchmentButton(onClick = { seed = Random.nextLong(0, 1_000_000).toString() }) { Text("Случайный сид", color = standardTextColor) }
                    }
                    PanelText("Учитывать искажение площади")
                    ParchmentCheck(merkatorProjection, {merkatorProjection = it})
                    Spacer(Modifier.height(8.dp))
                    PanelText("Планета (карта замкнута по горизонтали)")
                    ParchmentCheck(planet, { planet = it })
                    Spacer(Modifier.height(8.dp))
                    PanelText("Пресет рельефа")
                    Spacer(Modifier.height(8.dp))
                    for (row in ReliefPreset.entries.chunked(2)) {
                        Row {
                            for (p in row) {
                                ParchmentButton(onClick = {
                                    reliefPreset = p
                                    fraction = p.fraction; baseFrequency = p.baseFrequency; heightPower = p.heightPower
                                }) { Text((if (p == reliefPreset) "✓ " else "") + p.title, color = standardTextColor) }
                                Spacer(Modifier.width(26.dp))
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                    }
                    var expandedTech by remember { mutableStateOf(false) }
                    var expandedMagic by remember { mutableStateOf(false) }
                    PanelText("Максимальная техническая эра")
                    Box {
                        ParchmentButton(onClick = {expandedTech = true}) {
                            Text("Текущая эра: ${maxTechEra}", color = standardTextColor)
                        }
                        DropdownMenu(expandedTech, onDismissRequest = { expandedTech = false }) {
                            for (era in TechEra.entries) {
                                DropdownMenuItem(onClick = {maxTechEra = era; expandedTech = false}) {
                                    Text(era.toString())
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    PanelText("Максимальная магическая эра")
                    Box {
                        ParchmentButton(onClick = {expandedMagic = true}) {
                            Text("Текущая эра: ${maxMagicEra}", color = standardTextColor)
                        }
                        DropdownMenu(expandedMagic, onDismissRequest = { expandedMagic = false }) {
                            for (era in MagicEra.entries) {
                                DropdownMenuItem(onClick = {maxMagicEra = era; expandedMagic = false}) {
                                    Text(era.toString())
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    PanelText("Модификатор эры: ${(eraMod * 100).roundToInt()}%")
                    ParchmentSlider(
                        value = eraMod,
                        onValueChange = { eraMod = it},
                        valueRange = 0.1f..10f,
                        modifier = Modifier.width(260.dp)
                    )
                    PanelText("Число клеток: ${cellCount / 1000}k")
                    ParchmentSlider(
                        value = cellCount / 1000f,
                        onValueChange = { cellCount = it.roundToInt() * 1000 },
                        valueRange = 10f..300f,
                        modifier = Modifier.width(260.dp)
                    )
                    PanelText("Доля моря: ${(fraction * 100).roundToInt()}%")
                    ParchmentSlider(value = fraction, onValueChange = { fraction = it }, modifier = Modifier.width(260.dp))
                } else {
                    TabRow(
                        selectedTabIndex = subTab,
                        backgroundColor = plateColor,
                        contentColor = goldColor,
                        modifier = Modifier.width(500.dp)
                    ) {
                        PlateTab(selected = subTab == 0, onClick = { subTab = 0 },"Размеры")
                        PlateTab(selected = subTab == 1, onClick = { subTab = 1 }, "Климат")
                        PlateTab(selected = subTab == 2, onClick = { subTab = 2 }, "Рельеф")
                        PlateTab(selected = subTab == 3, onClick = { subTab = 3 }, "Гидрология")
                        PlateTab(selected = subTab == 4, onClick = { subTab = 4 }, "Границы")
                    }
                    Spacer(Modifier.height(8.dp))

                    if (subTab == 0) {
                        ParamField("Размер X (ширина, км)", width) { width = it }
                        ParamField("Размер Y (высота, км)", height) { height = it }
                        ParamField("Размер Z (макс. высота)", maxHeight) { maxHeight = it }
                    }
                    if (subTab == 1) {
                        Column(Modifier.width(260.dp)) {
                            ParamField("Широта снизу (от -90)", latitudeFrom) { latitudeFrom = it }
                            ParamField("Широта сверху (до 90)", latitudeTo) { latitudeTo = it }
                            ParamField("Температура экватора", equatorTemperature) { equatorTemperature = it }
                            ParamField("Температура северного полюса", northPoleTemperature) { northPoleTemperature = it }
                            ParamField("Температура южного полюса", southPoleTemperature) { southPoleTemperature = it }
                            ParamField("Изменение температуры с высотой", lapseRate) { lapseRate = it}
                            ParamField("Коэффицент влажности", humidity) { humidity = it }
                        }
                    }
                    if (subTab == 2) {
                        PanelText("Частота генерации (чем выше, тем больше материков): ${(baseFrequency * 100).roundToInt()}%")
                        ParchmentSlider (
                            value = baseFrequency,
                            onValueChange = { baseFrequency = it },
                            valueRange = 1f..10f,
                            modifier = Modifier.width(260.dp)
                        )
                        PanelText("Сглаживание высоких гор (чем больше - тем меньше гор): ${(heightPower * 100).roundToInt()}%")
                        ParchmentSlider (
                            value = heightPower,
                            onValueChange = { heightPower = it },
                            valueRange = 1f..10f,
                            modifier = Modifier.width(260.dp)
                        )
                    }
                    if (subTab == 3) {
                        ParamField("Минимальная влажность для реки", riverThreshold) {riverThreshold = it}
                        PanelText("Минимальная влажность для озера: ${(lakeMinMoisture * 100).roundToInt()}%")
                        ParchmentSlider (
                            value = lakeMinMoisture,
                            onValueChange = { lakeMinMoisture = it },
                            valueRange = 0f..1f,
                            modifier = Modifier.width(260.dp)
                        )
                    }
                    if (subTab == 4) {
                        PanelText("Количество точек кривых: ${(1 shl curveIterations) - 1} на ребро")
                        ParchmentSlider (
                            value = curveIterations.toFloat(),
                            onValueChange = { curveIterations = it.roundToInt() },
                            valueRange = 0f..5f,
                            steps = 4,
                            modifier = Modifier.width(260.dp)
                        )
                        PanelText("Кривизна прямых: ${(curveDisplacement * 100).roundToInt()}%")
                        ParchmentSlider (
                            value = curveDisplacement,
                            onValueChange = { curveDisplacement = it },
                            valueRange = 0f..0.4f,
                            modifier = Modifier.width(260.dp)
                        )
                    }
                }
            }
        } else {
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                PanelText(if (autosaveMinutes == 0) "Автосохранение: выключено" else "Автосохранение: раз в $autosaveMinutes мин")
                ParchmentSlider(
                    value = autosaveMinutes.toFloat(),
                    onValueChange = { autosaveMinutes = it.roundToInt() },
                    valueRange = 0f..30f,
                    steps = 29,
                    modifier = Modifier.width(260.dp)
                )
                PanelText("Минимальное приближение для отображения точек кривых: уровень $curvesMinLevel")
                ParchmentSlider(
                    value = curvesMinLevel.toFloat(),
                    onValueChange = { curvesMinLevel = it.roundToInt() },
                    valueRange = 0f..MAX_LEVEL.toFloat(),
                    steps = MAX_LEVEL - 1,
                    modifier = Modifier.width(260.dp)
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Row {
            ParchmentButton(enabled = params != null, onClick = {
                params?.let { onApply(it, AppSettings(autosaveMinutes, curvesMinLevel)) }
            }) { Text("Применить", color = standardTextColor) }
            Spacer(Modifier.width(26.dp))
            ParchmentButton(onClick = onBack) { Text("Назад", color = standardTextColor) }
        }
    }
}

@Composable
private fun ParamField(label: String, value: String, onChange: (String) -> Unit) {
    TextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        textStyle = TextStyle(color = standardTextColor),
        colors = TextFieldDefaults.textFieldColors(
            textColor = standardTextColor,
            backgroundColor = plateColor,
            cursorColor = goldColor,
            focusedLabelColor = goldColor,
            unfocusedLabelColor = standardTextColor,
            focusedIndicatorColor = goldColor,
            unfocusedIndicatorColor = frameColor
        ),
        modifier = Modifier
            .width(260.dp)
            .padding(vertical = 6.dp)
            .clip(RoundedCornerShape(4.dp))
            .border(1.dp, frameColor, RoundedCornerShape(4.dp))
    )
}