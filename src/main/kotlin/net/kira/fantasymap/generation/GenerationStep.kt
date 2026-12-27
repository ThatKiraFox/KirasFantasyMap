package net.kira.fantasymap.generation

import net.kira.fantasymap.generation.general.GenerationContext
import net.kira.fantasymap.generation.general.assignHeights
import net.kira.fantasymap.generation.general.assignLatitude
import net.kira.fantasymap.generation.society.assignPopulation
import net.kira.fantasymap.generation.general.assignTemperature
import net.kira.fantasymap.generation.general.assignZonalBiome
import net.kira.fantasymap.generation.hydrology.assignLakes
import net.kira.fantasymap.generation.hydrology.assignMoisture
import net.kira.fantasymap.generation.hydrology.assignRivers
import net.kira.fantasymap.generation.hydrology.createLakes
import net.kira.fantasymap.generation.hydrology.createRivers
import net.kira.fantasymap.generation.hydrology.cutRivers
import net.kira.fantasymap.generation.resources.assignResources
import net.kira.fantasymap.generation.society.assignMagicEra
import net.kira.fantasymap.generation.society.assignRacePotential
import net.kira.fantasymap.generation.society.createCultures
import net.kira.fantasymap.generation.society.createRaces
import net.kira.fantasymap.generation.society.createReligions
import net.kira.fantasymap.generation.society.expandCultures
import net.kira.fantasymap.generation.society.expandReligions
import net.kira.fantasymap.generation.society.findPopulationCores
import net.kira.fantasymap.generation.society.placeCores
import net.kira.fantasymap.model.resourses.DEFAULT_RESOURCES
import net.kira.fantasymap.render.curveEdges
import kotlin.random.Random

enum class GenerationStep(val id: Int, val run: (GenerationContext) -> Unit) {
    CURVE_EDGES(1, { c -> curveEdges(c.grid, Random(c.params.seed + 1), c.params.curveIterations, c.params.curveDisplacement) }),
    HEIGHT(2, { c -> assignHeights(c.grid, c.params.worldWidth, c.params.worldHeight, c.params.seed + 2, c.params.maxHeight,
        c.params.fraction, c.params.baseFrequency, c.params.heightPower, c.params.reliefPreset, c.params.planet) }),
    LATITUDE(3, { c -> assignLatitude(c.grid, c.params.worldHeight, c.params.latitudeFrom, c.params.latitudeTo) }),
    TEMPERATURE(4, { c -> assignTemperature(c.grid, c.params.equatorTemperature, c.params.northPoleTemperature, c.params.southPoleTemperature, c.params.lapseRate) }),
    MOISTURE(5, { c -> assignMoisture(c.grid, c.params.worldWidth, c.params.worldHeight, c.params.seed + 3, c.params.humidity, c.params.planet) }),
    RIVERS(6, { c -> c.order = assignRivers(c.grid, c.params.maxHeight, c.params.riverThreshold) }),
    LAKES(7, { c -> assignLakes(c.grid, c.params.lakeMinMoisture) }),
    CUT_RIVERS(8, { c -> c.riverSteps = cutRivers(c.grid, c.order, c.params.worldWidth, c.params.worldHeight, Random(c.params.seed + 4), c.params.riverThreshold) }),
    CREATE_LAKES(9, { c -> createLakes(c.grid) }),
    CREATE_RIVERS(10, { c -> createRivers(c.grid, c.order, c.riverSteps, c.params.riverThreshold) }),
    BIOMES(11, { c -> assignZonalBiome(c.grid, c.params.riverThreshold) }),
    RACES(13, { c ->
        c.races = createRaces(Random(c.params.seed + 5), c.nameBases)
        c.grid.races = c.races
        c.racePotential = assignRacePotential(c.grid, c.races)
    }),
    POPULATION_CORES(14, { c -> c.populationCores = findPopulationCores(c.grid, c.racePotential) }),
    CULTURES_AND_RELIGIONS(15, { c ->
        val random = Random(c.params.seed + 6)
        c.cultures = createCultures(random, c.nameBases)
        c.religions = createReligions(random, c.nameBases)
        c.grid.cultures = c.cultures
        c.grid.religions = c.religions
        c.startingCores = placeCores(c.populationCores, c.cultures, c.religions, random)
    }),
    //Prob will be needed to move
    EXPANSION(16, { c ->
        val cores = c.startingCores!!
        c.culturePotential = expandCultures(c.grid, c.cultures, cores.cultures, c.params.riverThreshold) //Mix here
        c.religionPotential = expandReligions(c.grid, c.religions, cores.religions, c.params.riverThreshold)
    }),
    TECH_ERA(18, {c -> assignTechEra(c)}),
    MAGIC_ERA(19, {c -> assignMagicEra(c) }),
    POPULATION(12, {c -> assignPopulation(c) }),
    RESOURCES(17, { c ->
        c.grid.resources = DEFAULT_RESOURCES
        assignResources(c.grid, c.grid.resources, c.params.seed, c.params.riverThreshold)
    });


    companion object {
        fun byId(id: Int): GenerationStep = entries
            .first { it.id == id }
    }
}

fun GenerationStep.loadingString() = when (this) {
    GenerationStep.CURVE_EDGES -> "Чтобы хлопнуть в ладоши нужны две руки..."
    GenerationStep.HEIGHT -> "Все равно будет выше, чем ты"
    GenerationStep.LATITUDE -> "Длина имеет значение("
    GenerationStep.TEMPERATURE -> "К сожалению, косинусы и синусы пригодились"
    GenerationStep.MOISTURE -> "Закрываем окна на собрании душнил"
    GenerationStep.RIVERS -> "Создаем задания для бобров"
    GenerationStep.LAKES -> "Воруем формы озер из Финляндии"
    GenerationStep.CUT_RIVERS -> "Нарезаем ваших близких"
    GenerationStep.CREATE_LAKES -> "Просим Посейдона залить ямы"
    GenerationStep.CREATE_RIVERS -> "Текут также красиво, как слезы твоих бывших"
    GenerationStep.BIOMES -> "В следующий раз не давайте детям кисточки"
    GenerationStep.POPULATION -> "Закидываем ваших друзей в мир"
    GenerationStep.RACES -> "Добавляем генные модификации в людей"
    GenerationStep.POPULATION_CORES -> "Вычисляем где будет вечеринка"
    GenerationStep.CULTURES_AND_RELIGIONS -> "Добавляем сомнительные традиции"
    GenerationStep.EXPANSION -> "Проводим священные войны"
    GenerationStep.RESOURCES -> "Делимся координатами с кладменом"
    GenerationStep.TECH_ERA -> "Выделяем субсидии для ученых"
    GenerationStep.MAGIC_ERA -> "Познаем альтернативную энергию"
}