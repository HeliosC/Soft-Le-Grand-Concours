package year2026.day03

import println
import readInput
import kotlin.math.min

fun main() {
    fun parseInput(input: List<String>): Triple<Map<Int, List<Int>>, Map<Int, List<Int>>, List<Pair<Int, Int>>> {
        val treeByX = mutableMapOf<Int, List<Int>>()
        val treeByY = mutableMapOf<Int, List<Int>>()
        val trees = mutableListOf<Pair<Int, Int>>()

        input.forEachIndexed { y, row ->
            row.forEachIndexed { x, part ->
                if (part == '#') {
                    val xList = treeByX.getOrDefault(x, emptyList()).toMutableList()
                    xList.add(y)
                    treeByX[x] = xList

                    val yList = treeByY.getOrDefault(y, emptyList()).toMutableList()
                    yList.add(x)
                    treeByY[y] = yList

                    trees.add(x to y)
                }
            }
        }

        return Triple(treeByX, treeByY, trees)
    }

    fun part1(input: List<String>): Int {
        var score = 0

        val (treeByX, treeByY, trees) = parseInput(input)

        trees.forEach { (x, y) ->
            val yList = treeByX[x]!!.let { it.drop(it.indexOf(y) + 1) }
            val xList = treeByY[y]!!.let { it.drop(it.indexOf(x) + 1) }

            xList.forEach { lastX ->
                yList.forEach { lastY ->
                    if (trees.contains(lastX to lastY) && lastX - x == lastY - y) {
                        score++
                    }
                }
            }
        }

        return score
    }

    fun part2(input: List<String>): Int {
        var score = 0

        val (treeByX, treeByY, trees) = parseInput(input)

        trees.forEach { (startX, startY) ->
            for (delta in 0..min(startX, input.lastIndex-startY)) {
                val x = startX - delta
                val y = startY + delta

                val yList = treeByX[x]?.filter { it > startY } ?: continue
                val xList = treeByY[y]?.filter { it > startX } ?: continue

                xList.forEach { lastX ->
                    yList.forEach { lastY ->
                        if (trees.contains(lastX - delta to lastY + delta) && lastX - startX == lastY - startY) {
                            score++
                        }
                    }
                }
            }
        }

        return score
    }

    val testInput = readInput("03", 2026, testData = true)
    val input = readInput("03", 2026)

    //part1(input).println()
    part2(input).println()

    check(part1(testInput) == 91)
    check(part2(testInput) == 196)
    check(part1(input) == 400)
    check(part2(input) == 2228)
}
