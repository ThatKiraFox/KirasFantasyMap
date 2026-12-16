package net.kira.fantasymap.model.resourses

import net.kira.fantasymap.model.Biomes

enum class ResourceRarity(val spawnModifier: Float) {
    COMMON(2f),
    RARE(1f),
    EPIC(0.5f),
    VALUABLE(0.25f)
}

sealed interface ResourceSpawnAreas {
    data class Biome(val biome: Biomes) : ResourceSpawnAreas
    data class Elevation(val range: IntRange) : ResourceSpawnAreas
    data class Coastal(val maxDistanceKm: Int) : ResourceSpawnAreas
    data class Temperature(val range: IntRange): ResourceSpawnAreas
    // data class Humidity(val range: Pair<Float>): ResourceSpawnAreas
    // maybe?
    object River : ResourceSpawnAreas
}

enum class ResourceType {
    NATURAL,
    AGRARIAN,
    CRAFTABLE
}

class ResourceGroup (
    val resourceId: Int,
    val amount: Float
)
class Resource(
    val name: String,
    val description: String,
    val rarity: ResourceRarity,
    val areas: Set<ResourceSpawnAreas>,
    val type: ResourceType,
    val amount: Float
)