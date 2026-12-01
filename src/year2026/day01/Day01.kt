package year2026.day01

import println
import readInput

fun main() {
    fun part1(input: List<String>): Int {
        val frequencies = mutableMapOf<Int, Int>()

        input.forEach { thing ->
            val thing = thing.toInt()
            frequencies[thing] = frequencies.getOrDefault(thing, 0) + 1
        }

        return frequencies.toList().sortedByDescending { it.second }.take(3).map { it.first }.reduce { a,b ->
            a * b
        }
    }

    fun part2(input: List<String>): Int {
        val frequencies = mutableMapOf<Int, Int>()

        input.forEach { thing ->
            val thing = thing.toInt()
            frequencies[thing] = frequencies.getOrDefault(thing, 0) + 1
        }

        return frequencies.toList().sortedBy { it.second }.take(3).map { it.first }.reduce { a,b ->
            a * b
        }
    }

    val testInput = readInput("01", 2026, testData = true)
    val input = readInput("01", 2026)

    part1(input).println()
    part2(input).println()

    check(part1(testInput) == 186276)
    check(part2(testInput) == 193050)
    check(part1(input) == 114404778)
    check(part2(input) == 301848182)
}
