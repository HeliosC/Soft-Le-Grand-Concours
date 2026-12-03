package year2026.day02

import println
import readInput

fun main() {
    val waypointPattern = "roygbv"

    fun part1(input: List<String>): Int {
        var score = 0

        val program = input.first()
        var position = 0

        program.forEach { target ->
            val newPosition = waypointPattern.indexOf(target)
            val travel = newPosition - position
            score += if (travel > 0) travel else travel + 6
            position = newPosition
        }

        return score
    }

    fun part2(input: List<String>): Int {
        var score = 0

        val program = input.first()
        var position = 0

        val wpMultiplicity = program.toSet()
            .associateWith { wp -> program.count { it == wp } }.toMutableMap()

        while (wpMultiplicity.isNotEmpty()) {
            for (travel in 6 downTo 1) {
                val newPosition = (position + travel) % 6
                val wp = waypointPattern[newPosition]
                if (!wpMultiplicity.containsKey(wp))
                    continue

                score += travel + 6 * (wpMultiplicity[wp]!! - 1)
                wpMultiplicity.remove(wp)
                position = newPosition
                break
            }
        }

        return score
    }

    val testInput = readInput("02", 2026, testData = true)
    val input = readInput("02", 2026)

    //part1(testInput).println()
    part2(input).println()

    check(part1(testInput) == 23)
    check(part2(testInput) == 103)
    check(part1(input) == 3600)
    check(part2(input) == 5911)
}
