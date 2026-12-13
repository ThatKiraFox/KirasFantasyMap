package net.kira.fantasymap.render

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.LocalContentColor
import androidx.compose.material.Text
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Tab
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.loadImageBitmap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.useResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.platform.Font
import androidx.compose.ui.unit.*
import kotlin.math.roundToInt
import kotlin.random.Random

val TitleFont = FontFamily(Font("fonts/Dunwich_Ink.otf"))

private val tableImage: ImageBitmap by lazy { useResource("textures/woodtexture.png", ::loadImageBitmap) }
private val parchmentImage: ImageBitmap by lazy { useResource("textures/parchment.png", ::loadImageBitmap) }

private val ornamentLeft by lazy { useResource("textures/border_left.png", ::loadImageBitmap) }
private val ornamentMid by lazy { useResource("textures/border_mid.png", ::loadImageBitmap) }
private val ornamentRight by lazy { useResource("textures/border_right.png", ::loadImageBitmap) }

// Полоса орнамента вдоль верхней или нижней стороны, центр полосы на линии centerY.
private const val ORNAMENT_OVERHANG = 0.3f   // доля ширины конца, на которую полоса выходит за кнопку с каждой стороны

private fun DrawScope.drawOrnament(centerY: Float, height: Float) {
    val scale = height / ornamentLeft.height
    val leftWidth = ornamentLeft.width * scale
    val rightWidth = ornamentRight.width * scale
    val overhang = leftWidth * ORNAMENT_OVERHANG
    val startX = -overhang
    val totalWidth = size.width + 2f * overhang
    val midWidth = totalWidth - leftWidth - rightWidth
    if (midWidth <= 0f) return
    val top = (centerY - height / 2f).roundToInt()
    val h = height.roundToInt()
    drawImage(ornamentLeft, dstOffset = IntOffset(startX.roundToInt(), top), dstSize = IntSize(leftWidth.roundToInt(), h), filterQuality = FilterQuality.High)
    drawImage(ornamentMid, dstOffset = IntOffset((startX + leftWidth).roundToInt(), top), dstSize = IntSize(midWidth.roundToInt() + 1, h), filterQuality = FilterQuality.High)
    drawImage(ornamentRight, dstOffset = IntOffset((startX + totalWidth - rightWidth).roundToInt(), top), dstSize = IntSize(rightWidth.roundToInt(), h), filterQuality = FilterQuality.High)
}
@Composable
fun ParchmentButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    val source = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(6.dp)
    val hovered by source.collectIsHoveredAsState()
    val pressed by source.collectIsPressedAsState()
    val highlight by animateFloatAsState(if (hovered && enabled) 1f else 0f, tween(150))
    val borderColor = lerp(frameColor, sparkColor, highlight)
    val elevation = when {
        !enabled -> 0.dp
        pressed -> 1.dp
        else -> 5.dp
    }
    val sparks = rememberSparks(hovered && enabled)
    Row(
        modifier
            .alpha(if (enabled) 1f else 0.5f)
            .drawWithContent {
                if (highlight > 0f) {
                    drawRoundRect(
                        sparkColor.copy(alpha = 0.35f * highlight),
                        cornerRadius = CornerRadius(6.dp.toPx()),
                        style = Stroke(width = 8.dp.toPx())
                    )
                }
                drawContent()
                val h = 14.dp.toPx()
                drawOrnament(0f, h)
                drawOrnament(size.height, h)
            }
            .sparkGlow(sparks, highlight, 6.dp) {
                val h = 14.dp.toPx()
                drawOrnament(0f, h)
                drawOrnament(size.height, h)
            }
            .shadow(elevation, shape, clip = false)
            .clip(shape)
            .background(ShaderBrush(ImageShader(parchmentImage, TileMode.Mirror, TileMode.Mirror)))
            .border(2.dp, borderColor, shape)
            .hoverable(source)
            .clickable(source, null, enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CompositionLocalProvider(LocalContentColor provides inkColor) { content() }
    }
}

@Composable
fun ParchmentCheck(checked: Boolean, onChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    val source = remember { MutableInteractionSource() }
    val hovered by source.collectIsHoveredAsState()
    val sparks = rememberSparks(hovered)
    val highlight by animateFloatAsState(if (hovered) 1f else 0f, tween(150))
    val shape = RoundedCornerShape(4.dp)
    Canvas(
        modifier
            .size(28.dp)
            .sparkGlow(sparks, highlight, 4.dp)
            .clip(shape)
            .background(ShaderBrush(ImageShader(parchmentImage, TileMode.Mirror, TileMode.Mirror)))
            .border(2.dp, lerp(frameColor, sparkColor, highlight), shape)
            .hoverable(source)
            .clickable(source, null) { onChange(!checked) }
    ) {
        val stroke = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = size.width
        val h = size.height
        val path = Path()
        if (checked) {
            path.moveTo(w * 0.28f, h * 0.28f); path.lineTo(w * 0.72f, h * 0.72f)
            path.moveTo(w * 0.72f, h * 0.28f); path.lineTo(w * 0.28f, h * 0.72f)
        }
        drawPath(path, standardTextColor, style = stroke)
    }
}

enum class SealKind(val label: String, val hoverColor: Color, val tilt: Float) {
    YES("Да", yesSealColor, -5f),
    NO("Нет", noSealColor, 4f)
}



@Composable
fun Seal(kind: SealKind, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    val hovered by source.collectIsHoveredAsState()
    val color = if (hovered) kind.hoverColor else sealColor
    val sparks = rememberSparks(hovered)
    Box(
        modifier.size(88.dp).rotate(kind.tilt).sparkGlow(sparks, 0f, 0.dp).hoverable(source).clickable(source, null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painterResource("textures/paw.png"), null,
            modifier = Modifier.fillMaxSize(),
            colorFilter = ColorFilter.tint(color, BlendMode.SrcIn)
        )
        Text(
            kind.label, color = parchmentColor, fontFamily = TitleFont, fontSize = 16.sp,
            modifier = Modifier.offset(y = 15.dp)
        )
    }
}

fun Modifier.table(): Modifier =
    background(ShaderBrush(ImageShader(tableImage, TileMode.Mirror, TileMode.Mirror)))

@Composable
fun TitleText(text: String, size: TextUnit = 24.sp) {
    Text(text, fontFamily = TitleFont, fontSize = size, color = standardTextColor, modifier = Modifier.padding(4.dp))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParchmentSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null
) {
    val colors = SliderDefaults.colors(
        activeTrackColor = goldColor,
        inactiveTrackColor = sealColor,
        activeTickColor = sealColor,
        inactiveTickColor = goldColor
    )
    val source = remember { MutableInteractionSource() }
    val hovered by source.collectIsHoveredAsState()
    val dragged by source.collectIsDraggedAsState()
    val sparks = rememberSparks(hovered || dragged)
    Slider(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.hoverable(source),
        interactionSource = source,
        valueRange = valueRange,
        steps = steps,
        onValueChangeFinished = onValueChangeFinished,
        colors = colors,
        thumb = {
            Box(Modifier.size(28.dp).sparkGlow(sparks, 0f, 14.dp)) {
                Image(
                    painterResource("textures/paw.png"), null,
                    modifier = Modifier.fillMaxSize(),
                    colorFilter = ColorFilter.tint(parchmentColor)
                )
            }
        },
        track = { sliderState ->
            SliderDefaults.Track(
                sliderState = sliderState,
                colors = colors,
                thumbTrackGapSize = 0.dp,
                drawStopIndicator = null
            )
        }
    )
}

@Composable
fun PlateTab(selected: Boolean, onClick: () -> Unit, title: String) {
    Tab(
        selected = selected,
        onClick = onClick,
        selectedContentColor = goldColor,
        unselectedContentColor = standardTextColor,
        text = { Text(title) }
    )
}

val sparkColor = Color(0xFFB66BFF)        // фиолетовый, свечение вокруг искры
val sparkCoreColor = Color(0xFFE8D2FF)    // светлая середина

private const val SPARK_LIFE = 1f             // секунд жизни
private const val SPARKS_PER_SECOND = 6f

class SparkField {
    private class Spark(var x: Float, var y: Float, val vx: Float, val vy: Float, val radius: Float) {
        var age = 0f
    }

    private val sparks = ArrayList<Spark>()
    var width = 0f
    var height = 0f
    var density = 1f
    var frame by mutableLongStateOf(0L)        // меняется каждый кадр, по нему перерисовывается кнопка
        private set

    // Идёт, пока кнопка под курсором или остались живые искры.
    suspend fun run(hovered: Boolean) {
        var last = withFrameNanos { it }
        var toSpawn = 0f
        while (hovered || sparks.isNotEmpty()) {
            val now = withFrameNanos { it }
            val dt = ((now - last) / 1_000_000_000f).coerceAtMost(0.05f)
            last = now
            if (hovered) {
                toSpawn += SPARKS_PER_SECOND * dt
                while (toSpawn >= 1f) { spawn(); toSpawn -= 1f }
            }
            for (spark in sparks) {
                spark.age += dt
                spark.x += spark.vx * dt
                spark.y += spark.vy * dt
            }
            sparks.removeAll { it.age >= SPARK_LIFE }
            frame = now
        }
    }

    private fun spawn() {
        if (width <= 0f) return
        val y = if (Random.nextBoolean()) 0f else height
        sparks.add(Spark(
            x = Random.nextFloat() * width, y = y,
            vx = (Random.nextFloat() - 0.5f) * 20f * density,
            vy = -(15f + Random.nextFloat() * 30f) * density,
            radius = (1.5f + Random.nextFloat() * 2f) * density
        ))
    }

    fun draw(scope: DrawScope) {
        frame                                      // подписка на перерисовку
        for (spark in sparks) {
            val alpha = 1f - spark.age / SPARK_LIFE
            scope.drawCircle(sparkColor.copy(alpha = alpha * 0.35f), spark.radius * 2.5f, Offset(spark.x, spark.y))
            scope.drawCircle(sparkCoreColor.copy(alpha = alpha), spark.radius, Offset(spark.x, spark.y))
        }
    }
}

// Поле искр, которое запускается, пока active = true.
@Composable
fun rememberSparks(active: Boolean): SparkField {
    val field = remember { SparkField() }
    field.density = LocalDensity.current.density
    LaunchedEffect(active) { field.run(active) }
    return field
}

// Свечение под элементом, затем сам элемент, затем overlay (орнамент) и искры. Ничего не обрезается.
fun Modifier.sparkGlow(field: SparkField, highlight: Float, corner: Dp, overlay: DrawScope.() -> Unit = {}): Modifier =
    onSizeChanged { field.width = it.width.toFloat(); field.height = it.height.toFloat() }
        .drawWithContent {
            if (highlight > 0f) {
                drawRoundRect(
                    sparkColor.copy(alpha = 0.35f * highlight),
                    cornerRadius = CornerRadius(corner.toPx()),
                    style = Stroke(width = 8.dp.toPx())
                )
            }
            drawContent()
            overlay()
            field.draw(this)
        }