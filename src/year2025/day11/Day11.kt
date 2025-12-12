package year2025.day11

import println
import readInput

data class PathCount(
    val none: Long,
    val onlyFft: Long,
    val onlyDac: Long,
    val both: Long
) {
    fun countForDevice(device: String): PathCount {
        val fft = device == "fft"
        val dac = device == "dac"

        return PathCount(
            none = if (!fft && !dac) none else 0,
            onlyFft = when {
                dac -> 0
                fft -> onlyFft + none
                else -> onlyFft
            },
            onlyDac = when {
                fft -> 0
                dac -> onlyDac + none
                else -> onlyDac
            },
            both = when {
                fft -> onlyDac + both
                dac -> onlyFft + both
                else -> both
            }
        )
    }

    operator fun plus(b: PathCount) =
        PathCount(
            none = this.none + b.none,
            onlyFft = this.onlyFft + b.onlyFft,
            onlyDac = this.onlyDac + b.onlyDac,
            both = this.both + b.both,
        )
}

fun main() {
    fun parseInput(input: List<String>): Map<String, Set<String>> =
        input.associate { line ->
            line.split(": ").let {
                it.first() to it.last().split(" ").toSet()
            }
        }

    fun part1(input: List<String>): Long {
        pathsByDevice.clear()
        val devices = parseInput(input)

        return findPaths(listOf(), "you", devices).run { none + onlyDac + onlyFft + both }
    }

    fun part2(input: List<String>): Long {
        pathsByDevice.clear()
        val devices = parseInput(input)

        return findPaths(listOf(), "svr", devices).both
    }

    val testInput = readInput("11", 2025, testData = true)
    val testInput2 = readInput("11", 2025, testData = true, suffix = "2")
    val input = readInput("11", 2025)

    part1(input).println()
    part2(input).println()

    check(part1(testInput) == 5L)
    check(part2(testInput2) == 2L)
    check(part1(input) == 566L)
    check(part2(input) == 331837854931968)
}

val pathsByDevice: MutableMap<String, PathCount> = mutableMapOf()

fun findPaths(path: List<String>, currentDevice: String, devices: Map<String, Set<String>>): PathCount {
    if (currentDevice == "out") {
        return PathCount(none = 1, onlyFft = 0, onlyDac = 0, both = 0)
    }

    val newPath = path + listOf(currentDevice)
    val newPaths = pathsByDevice.getOrPut(currentDevice) {
        devices[currentDevice]!!.map { newDevice ->
            findPaths(newPath, newDevice, devices).countForDevice(currentDevice)
        }.reduce { acc, pathCount -> acc + pathCount }
    }

    return newPaths
}
