package net.kira.fantasymap.model

import net.kira.fantasymap.generation.general.ReliefPreset
import net.kira.fantasymap.render.DEFAULT_DISPLACEMENT
import net.kira.fantasymap.render.DEFAULT_ITERATIONS

class GenerationParams(
    val worldWidth: Float, val worldHeight: Float, val cellCount: Int,
    val seed: Long, val maxHeight: Int, val fraction: Float,
    val latitudeFrom: Float = -90f, val latitudeTo: Float = 90f,
    val equatorTemperature: Float = 26.2f,
    val northPoleTemperature: Float = -18.3f,
    val southPoleTemperature: Float = -18.3f,
    val lapseRate: Float = 6.5f,
    val humidity: Float = 1f,
    val lakeMinMoisture: Float = 0.2f,
    val riverThreshold: Float = 50f,
    val baseFrequency: Float = 2f,
    val heightPower: Float = 3f,
    val mercatorProjection: Boolean = true,
    val curveIterations: Int = DEFAULT_ITERATIONS,
    val curveDisplacement: Float = DEFAULT_DISPLACEMENT,
    val reliefPreset: ReliefPreset = ReliefPreset.CONTINENT,
    val planet: Boolean = true,
    val maxTechEra: TechEra = TechEra.MEDIEVAL,
    val maxMagicEra: MagicEra = MagicEra.NONE,
    val eraMod: Float = 1f
)