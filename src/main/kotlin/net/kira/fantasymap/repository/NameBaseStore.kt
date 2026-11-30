package net.kira.fantasymap.repository

import net.kira.fantasymap.model.NameBase
import java.io.File

object NameBaseStore {
    private val folder = File(System.getProperty("user.home"), ".fantasymap/namebases")

    // Встроенные базы лежат в src/main/resources/namebases/. Список имён файлов зашит здесь.
    private val defaults = listOf("elven", "dwarven", "human")

    // Копирует встроенные базы, которых ещё нет в папке. Уже существующие файлы не трогает.
    private fun installDefaults() {
        folder.mkdirs()
        for (name in defaults) {
            val target = File(folder, "$name.txt")
            if (target.exists()) continue
            val source = NameBaseStore::class.java.getResourceAsStream("/namebases/$name.txt") ?: continue
            source.use { input -> target.outputStream().use { input.copyTo(it) } }
        }
    }

    // Порядок по имени файла, чтобы id не менялись между запусками.
    fun loadAll(): List<NameBase> {
        installDefaults()
        return (folder.listFiles { f -> f.extension == "txt" } ?: emptyArray())
            .sortedBy { it.name }
            .mapIndexed { id, file ->
                val examples = file.readText().split(',').map { it.trim() }.filter { it.isNotEmpty() }
                NameBase(id, file.nameWithoutExtension, examples)
            }
    }
}