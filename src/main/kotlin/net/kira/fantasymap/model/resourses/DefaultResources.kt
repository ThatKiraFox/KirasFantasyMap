package net.kira.fantasymap.model.resourses

import net.kira.fantasymap.model.Biomes
import net.kira.fantasymap.model.resourses.ResourceSpawnAreas.*
private const val BASE = 100f

private fun natural(name: String, rarity: ResourceRarity, vararg areas: ResourceSpawnAreas) =
    Resource(name, "", rarity, areas.toSet(), ResourceType.NATURAL, BASE)

private fun agrarian(name: String, rarity: ResourceRarity, vararg areas: ResourceSpawnAreas) =
    Resource(name, "", rarity, areas.toSet(), ResourceType.AGRARIAN, BASE)

val DEFAULT_RESOURCES: List<Resource> = listOf(
    natural("Древесина", ResourceRarity.COMMON,
        ResourceSpawnAreas.Biome(Biomes.TAIGA), ResourceSpawnAreas.Biome(Biomes.MIXED_FOREST),
        ResourceSpawnAreas.Biome(Biomes.BROADLEAF_FOREST),
        Biome(Biomes.TROPICAL_FOREST), Biome(Biomes.RAINFOREST)),
    natural("Камень", ResourceRarity.COMMON, Elevation(300..9000)),
    natural("Глина", ResourceRarity.COMMON, River),
    natural("Рыба", ResourceRarity.COMMON, Coastal(8)),
    natural("Соль", ResourceRarity.RARE, Coastal(6)),
    natural("Янтарь", ResourceRarity.EPIC, Coastal(8), Temperature(-20..15)),
    natural("Пушнина", ResourceRarity.COMMON, Biome(Biomes.TAIGA), Biome(Biomes.TUNDRA), Biome(Biomes.COLD_STEPPE)),
    natural("Железо", ResourceRarity.RARE, Elevation(200..9000)),
    natural("Медь", ResourceRarity.RARE, Elevation(100..9000)),
    natural("Золото", ResourceRarity.EPIC, Elevation(500..9000)),
    natural("Серебро", ResourceRarity.EPIC, Elevation(400..9000)),
    natural("Самоцветы", ResourceRarity.VALUABLE, Elevation(800..9000)),

    agrarian("Пшеница", ResourceRarity.COMMON,
        Biome(Biomes.GRASSLAND), Biome(Biomes.FOREST_STEPPE), Biome(Biomes.STEPPE), Biome(Biomes.FLOODPLAIN),
        Temperature(5..30)),
    agrarian("Рожь", ResourceRarity.COMMON,
        Biome(Biomes.FOREST_STEPPE), Biome(Biomes.MIXED_FOREST), Biome(Biomes.GRASSLAND),
        Temperature(-5..20)),
    agrarian("Скот", ResourceRarity.COMMON,
        Biome(Biomes.STEPPE), Biome(Biomes.GRASSLAND), Biome(Biomes.COLD_STEPPE)),
    agrarian("Лошади", ResourceRarity.RARE, Biome(Biomes.STEPPE), Biome(Biomes.GRASSLAND)),
    agrarian("Виноград", ResourceRarity.RARE,
        Biome(Biomes.GRASSLAND), Biome(Biomes.FOREST_STEPPE), Biome(Biomes.SAVANNA),
        Temperature(12..30)),
    agrarian("Рис", ResourceRarity.RARE,
        Biome(Biomes.FLOODPLAIN), Biome(Biomes.TROPICAL_FOREST), Temperature(18..40)),
    agrarian("Хлопок", ResourceRarity.RARE,
        Biome(Biomes.SAVANNA), Biome(Biomes.FLOODPLAIN), Temperature(20..40)),
    agrarian("Специи", ResourceRarity.EPIC,
        Biome(Biomes.TROPICAL_FOREST), Biome(Biomes.RAINFOREST), Temperature(22..40)),
)