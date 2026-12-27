package net.kira.fantasymap.model.society.race

import net.kira.fantasymap.model.Biomes

sealed interface LivingPreference {
    val weight: Float
    data class Biome(val biome: Biomes, override val weight: Float) : LivingPreference
    data class Elevation(val range: IntRange, override val weight: Float) : LivingPreference
    data class Coastal(val maxDistanceKm: Int, override val weight: Float) : LivingPreference
}


class Race (
    val id: Int,
    val outName: String, //Внешнее имя (как расу называют в нашем мире
    val inName: String, //Внутреннее имя (как расу называют внутри сгенерированного мира)
    val livingPreferences: Set<LivingPreference>, //В каких условиях раса предпочитает обитать
    val lifespan: Int, //До скольки в среднем особи данной расы живут в годах. -1 для рас с неопределённым\бесконечным значением (не могут умереть от старости)
    val fertilityModifier: Float, // Множитель населения. 1.0 = базовая норма
    val magicUsers: Float, //Процент представителей расы способных к магии/колдовству.
    val description: String //Косметические данные (текст) о расе
)