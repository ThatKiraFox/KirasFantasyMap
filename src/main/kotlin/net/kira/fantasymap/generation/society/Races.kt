package net.kira.fantasymap.generation.society

import net.kira.fantasymap.generation.general.NameGenerator
import net.kira.fantasymap.model.Biomes
import net.kira.fantasymap.model.NameBase
import net.kira.fantasymap.model.society.race.LivingPreference
import net.kira.fantasymap.model.society.race.Race
import net.kira.fantasymap.model.society.race.RaceTemplate
import kotlin.random.Random

const val RACE_COUNT = 3
private const val JITTER = 0.1f      // на сколько рандом может сдвинуть числа заготовки, в долях

val RACE_TEMPLATES = listOf(
    RaceTemplate(
        "Человек",
        setOf(
            LivingPreference.Biome(Biomes.GRASSLAND, 0.3f),
            LivingPreference.Biome(Biomes.FOREST_STEPPE, 0.3f),
            LivingPreference.Biome(Biomes.FLOODPLAIN, 0.3f),
            LivingPreference.Coastal(100, 0.2f)
        ),
        lifespan = 70, fertilityModifier = 1.0f, magicUsers = 0.5f
    ),
    RaceTemplate(
        "Эльф",
        setOf(
            LivingPreference.Biome(Biomes.BROADLEAF_FOREST, 0.5f),
            LivingPreference.Biome(Biomes.MIXED_FOREST, 0.5f),
            LivingPreference.Biome(Biomes.DESERT, -0.5f)
        ),
        lifespan = 500, fertilityModifier = 0.7f, magicUsers = 1f
    ),
    RaceTemplate(
        "Гном",
        setOf(
            LivingPreference.Elevation(800..9000, 0.6f),
            LivingPreference.Elevation(0..200, -0.3f)
        ),
        lifespan = 250, fertilityModifier = 0.85f, magicUsers = 0.35f
    )
)

// inName берётся из случайной базы имён. Random передаёт вызывающий: результат повторяется при том же сиде.
fun createRaces(random: Random, nameBases: List<NameBase>): List<Race> =
    RACE_TEMPLATES.take(RACE_COUNT).mapIndexed { id, template ->
        val base = nameBases[random.nextInt(nameBases.size)]
        Race(
            id = id,
            outName = template.outName,
            inName = NameGenerator(base).generate(random),
            livingPreferences = template.livingPreferences.map { shifted(it, random) }.toSet(),
            lifespan = jittered(template.lifespan.toFloat(), random).toInt(),
            fertilityModifier = jittered(template.fertilityModifier, random),
            description = template.description,
            magicUsers = template.magicUsers
        )
    }

private fun jittered(value: Float, random: Random) = value * (1f + (random.nextFloat() * 2f - 1f) * JITTER)

private fun shifted(preference: LivingPreference, random: Random): LivingPreference {
    val weight = preference.weight + (random.nextFloat() * 2f - 1f) * JITTER
    return when (preference) {
        is LivingPreference.Biome -> preference.copy(weight = weight)
        is LivingPreference.Elevation -> preference.copy(weight = weight)
        is LivingPreference.Coastal -> preference.copy(weight = weight)
    }
}