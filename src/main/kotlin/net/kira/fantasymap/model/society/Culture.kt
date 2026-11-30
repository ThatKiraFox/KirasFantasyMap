package net.kira.fantasymap.model.society

enum class SettlementPattern(
    val populationCount: Float,   // как POPULATION_COUNT
    val burgMinDistance: Float,   // как CORE_MIN_DISTANCE, км
    val fillDecay: Float,         // как FILL_DECAY, км
    val fillMin: Float            // как FILL_MIN
) {
    URBAN(120f, 150f, 200f, 0.05f),
    RURAL(80f, 250f, 300f, 0.1f),      // равно текущим константам
    TRIBAL(80f, 120f, 150f, 0.1f),
    NOMADIC(40f, 500f, 1000f, 0.3f)
}
class Culture(
    val id: Int,
    val name: String,
    val fertilityModifier: Float,
    val settlementPattern: SettlementPattern,
    val expansionKm: Float            // как далеко культура расширяется от ядра, км
)