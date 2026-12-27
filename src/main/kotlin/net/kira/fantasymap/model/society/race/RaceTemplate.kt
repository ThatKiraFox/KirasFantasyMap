package net.kira.fantasymap.model.society.race

class RaceTemplate(
    val outName: String,
    val livingPreferences: Set<LivingPreference>,
    val lifespan: Int,
    val fertilityModifier: Float,
    val description: String = "",
    val magicUsers: Float
)