package net.kira.fantasymap.model

enum class TechEra(
    val agrarianProductivityModifier: Float,
    val farmlandShare: Float,
    val farmWorkLoad: Float) {
    STONE_AGE(5f, 0.05f, 0.98f),
    BRONZE_AGE(20f, 0.10f, 0.95f),
    IRON_AGE(40f, 0.15f, 0.90f),
    MEDIEVAL(80f, 0.20f, 0.88f),
    INDUSTRIAL(150f, 0.40f, 0.60f),
    ELECTRIC(300f, 0.50f, 0.35f),
    MODERN(500f, 0.60f, 0.15f),
    CYBER(700f, 0.70f, 0.05f)
}

enum class MagicEra(
    val additionalPlowShare: Float,
    val removedFarmWorkLoad: Float
) {
    NONE(0f, 0f),
    WILD(0f, 0f),
    UNCONTROLLABLE(0f, 0f),
    RESTRICTED(0.02f, 0.05f),
    ELEMENTAL(0.05f, 0.15f),
    INSTITUTIONAL(0.10f, 0.30f),
    ARCANE_PEAK(0.20f, 0.60f),
    GOD_MAGES(0.30f, 0.90f)
}