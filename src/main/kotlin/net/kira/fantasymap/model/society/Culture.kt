package net.kira.fantasymap.model.society

enum class SettlementPattern(
    val burgMinDistance: Float,   // как CORE_MIN_DISTANCE, км
    val fillDecay: Float,         // как FILL_DECAY, км
    val fillMin: Float,            // как FILL_MIN
    val techEraModifier: Float
) {
    URBAN(150f, 200f, 0.05f, 1.25f),
    RURAL(250f, 300f, 0.1f, 1f),      // равно текущим константам
    TRIBAL( 120f, 150f, 0.1f, 0.8f),
    NOMADIC( 500f, 1000f, 0.3f, 0.6f)
}
class Culture(
    val id: Int,
    val name: String,
    val fertilityModifier: Float,
    val settlementPattern: SettlementPattern,
    val expansionKm: Float            // как далеко культура расширяется от ядра, км
)