package net.kira.fantasymap.render

import androidx.compose.ui.graphics.Color
import net.kira.fantasymap.model.MagicEra
import net.kira.fantasymap.model.TechEra

val WATER_COLORS = listOf<Color>(Color(0xFF64A0C2), Color(0xFF0B5EAC))
val GROUND_COLORS = listOf<Color>(Color(0xFF778F51),
    Color(0xFF456C35),
    Color(0xFF983B45),
    Color(0xFF92311E))
val backgroundColor = Color(0xFF1E2A3A)
val invalidCellColor = Color(0xFFFF4444)
val neighborCellColor = Color(0xFF66CCFF)
val smallCellColor = Color(0xFFFFA500)
val smallCellOutline = Color(0x66FFA500)
val neighborCellOutline = Color(0x5566CCFF)
val curvePointColor = Color(0xFF7CFC9A)
val handleBorderColor = Color(0xFF1E2A3A)
val failedEdit = Color(0x44FF4444)
val edit = Color(0x33FFFFFF)
val standardCellColor = Color.White
val standardCellOutline = Color(0x33FFFFFF)
val standardTextColor = Color.White
val standardTextBackground = Color(0x99000000)
val errorTextColor = Color(0xFFFF9999)
val errorTextBackground = Color(0xCC000000)
val mapBackgroundColor = Color(0xFF1E2A3A)
val riverColor = Color(0xFF3F7FBF)
val tundraColor = Color(40, 24, 17, 255)
val steppeColor = Color(149, 69, 29, 255)
val grasslandColor = Color(147, 170, 90, 255)
val savannaColor = Color(163, 107, 84, 255)
val desertColor = Color(182, 160, 120, 255)
val tropicalForestColor =  Color(97, 239, 2, 255)
val taigaColor = Color(26, 42, 24, 255)
val coldSteppeColor = Color(179, 206, 236, 255)
val iceDesertColor = Color(142, 231, 214, 255)
val broadLeafForestColor = Color(2, 57, 20, 255)
val rainForestColor = Color(11, 87, 4, 255)
val forestSteppeColor = Color(212, 155, 64, 255)
val mixedForestColor = Color(2, 113, 1, 255)
val savannaForestColor = Color(142, 151, 26, 255)
val oceanColor = Color(10, 19, 47, 255)
val seaColor = Color(22, 37, 76, 255)
val reefColor = Color(30, 31, 71, 255)
val shallowsColor = Color(16, 36, 62, 255)
val swampColor = Color(17, 36, 12, 255)
val floodplainColor = Color(102, 222, 150, 255)
val driedLakebedColor = Color(68, 67, 67, 255)
val oasisColor = Color(88, 158, 125, 255)
val galleryForestColor = Color(117, 128, 68, 255)
val glacierColor = Color(189, 243, 235, 255)
val regionOutlineColor = Color(0xFFFFB300)
val regionFillColor = Color(0x66FFB300)
val plateColor = Color(0xD93B2412)       // тёмно-коричневый, чуть прозрачный, чтобы стол и карта просвечивали
val parchmentColor = Color(0xFFE8D5A8)
val inkColor = Color(0xFF3B2412)
val frameColor = Color(0xFF6B4423)
val sealColor = Color(0xFF3B2412)
val yesSealColor = Color(0xFF3F7D3A)
val noSealColor = Color(0xFF9B2D2D)
val goldColor = Color(0xFFC9A24A)

fun TechEra.eraColor(): Color = when(this) {
    TechEra.STONE_AGE  -> Color(0xFF6B5B4B)
    TechEra.BRONZE_AGE -> Color(0xFF9C6B3F)
    TechEra.IRON_AGE   -> Color(0xFF7A8A99)
    TechEra.MEDIEVAL   -> Color(0xFF5E7A4E)
    TechEra.INDUSTRIAL -> Color(0xFF8A5A3C)
    TechEra.ELECTRIC   -> Color(0xFFC9A227)
    TechEra.MODERN     -> Color(0xFF3F7FA6)
    TechEra.CYBER      -> Color(0xFFB03A8C)
}

fun MagicEra.eraColor(): Color = when(this) {
    MagicEra.NONE -> Color.Black
    MagicEra.WILD -> Color(0xFF132A0E)
    MagicEra.UNCONTROLLABLE -> Color(0xFFbe7c1b)
    MagicEra.RESTRICTED -> Color(0xaFF0363c)
    MagicEra.ELEMENTAL -> Color(0xFF7e47e2)
    MagicEra.INSTITUTIONAL -> Color(0xFF506acf)
    MagicEra.ARCANE_PEAK -> Color(0xFF529e9b)
    MagicEra.GOD_MAGES -> Color(0xFFc8a649)
}