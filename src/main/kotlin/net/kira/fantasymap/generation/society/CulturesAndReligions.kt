package net.kira.fantasymap.generation.society

import net.kira.fantasymap.generation.general.NameGenerator
import net.kira.fantasymap.model.NameBase
import net.kira.fantasymap.model.mapgrid.Cell
import net.kira.fantasymap.model.society.*
import kotlin.random.Random

const val CULTURE_COUNT = 10
const val RELIGION_COUNT = 14
private const val CULTURE_FERTILITY_MIN = 0.8f
private const val CULTURE_FERTILITY_MAX = 1.2f
private const val CULTURE_EXPANSION_MIN = 400f      // км
private const val CULTURE_EXPANSION_MAX = 1200f

fun createCultures(random: Random, nameBases: List<NameBase>): List<Culture> {
    val generators = nameBases.map { NameGenerator(it) }
    return List(CULTURE_COUNT) { id ->
        Culture(
            id = id,
            name = generators[random.nextInt(generators.size)].generate(random),
            fertilityModifier = CULTURE_FERTILITY_MIN + random.nextFloat() * (CULTURE_FERTILITY_MAX - CULTURE_FERTILITY_MIN),
            settlementPattern = SettlementPattern.entries[random.nextInt(SettlementPattern.entries.size)],
            expansionKm = CULTURE_EXPANSION_MIN + random.nextFloat() * (CULTURE_EXPANSION_MAX - CULTURE_EXPANSION_MIN)
        )
    }
}

// Название и главное божество берутся из одной базы имён. area и population считаются позже.
fun createReligions(random: Random, nameBases: List<NameBase>): List<Religion> {
    val generators = nameBases.map { NameGenerator(it) }
    return List(RELIGION_COUNT) { id ->
        val generator = generators[random.nextInt(generators.size)]
        Religion(
            id = id,
            name = generator.generate(random),
            type = ReligionType.entries[random.nextInt(ReligionType.entries.size)],
            form = ReligionForm.entries[random.nextInt(ReligionForm.entries.size)],
            god = generator.generate(random),
            area = 0,
            population = 0
        )
    }
}

class StartingCores(val cultures: Map<Cell, Culture>, val religions: Map<Cell, Religion>)

// Ядра культур и религий в случайной части ядер населения. На клетке не больше одного ядра каждого вида.
fun placeCores(populationCores: List<Cell>, cultures: List<Culture>, religions: List<Religion>, random: Random): StartingCores {
    val cultureCells = populationCores.shuffled(random)
    val religionCells = populationCores.shuffled(random)
    return StartingCores(
        cultures = cultures.take(cultureCells.size).mapIndexed { i, culture -> cultureCells[i] to culture }.toMap(),
        religions = religions.take(religionCells.size).mapIndexed { i, religion -> religionCells[i] to religion }.toMap()
    )
}