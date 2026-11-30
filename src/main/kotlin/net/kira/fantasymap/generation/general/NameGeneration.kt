package net.kira.fantasymap.generation.general

import net.kira.fantasymap.model.NameBase
import kotlin.random.Random

private const val START = '^'
private const val END = '$'
private const val ATTEMPTS = 20

// Цепь Маркова по двум буквам. Строится один раз на базу, потом generate можно звать сколько угодно.
class NameGenerator(private val base: NameBase) {
    private val words = base.examples.map { it.trim().lowercase() }.filter { it.length >= 2 }
    private val known = words.toSet()
    private val chain = HashMap<String, ArrayList<Char>>()    // две буквы -> что может идти за ними

    init {
        for (word in words) {
            val padded = "$START$START$word$END"
            for (i in 2 until padded.length) {
                chain.getOrPut(padded.substring(i - 2, i)) { ArrayList() }.add(padded[i])
            }
        }
    }

    // Random передаёт вызывающий, поэтому результат повторяется при том же сиде.
    fun generate(random: Random): String {
        if (words.isEmpty()) return ""
        repeat(ATTEMPTS) {
            val result = StringBuilder()
            var key = "$START$START"
            while (result.length <= base.maxLength) {
                val options = chain[key] ?: break
                val next = options[random.nextInt(options.size)]
                if (next == END) break
                result.append(next)
                key = "${key[1]}$next"
            }
            val word = result.toString()
            if (word.length in base.minLength..base.maxLength && word !in known) return capitalize(word)
        }
        return capitalize(words[random.nextInt(words.size)])     // не вышло: берём пример как есть
    }

    private fun capitalize(word: String) = word.replaceFirstChar { it.uppercase() }
}