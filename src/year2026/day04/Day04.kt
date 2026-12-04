package year2026.day04

import println
import readInput


fun main() {
    val colors = "roygbv"

    fun barcodeTester(barcode: String, candidate: String): Boolean {
        return barcode.mapIndexed { i, color ->
            color == '?' || color == candidate[i]
        }.all { it }
    }

    fun barcodeGenerator(currentPattern: String, barcode: String, size: Int): String? {
        colors.forEach { color ->
            val newPattern = currentPattern + color
            if (newPattern.length == size) {
                val printed = newPattern.repeat(barcode.length / newPattern.length + 1).take(barcode.length)
                if (barcodeTester(barcode, printed)) {
                    return newPattern
                }
            } else {
                barcodeGenerator(newPattern, barcode, size)?.let { return it }
            }
        }

        return null
    }

    fun part1(input: List<String>): Int {
        var score = 0

        input.forEach { barcode ->
            for (size in 1..barcode.length) {
                barcodeGenerator("", barcode, size)?.let {
                    score += it.length
                    return@forEach
                }
            }
        }

        return score
    }

    fun part2(input: List<String>): Int {
        val barcode = input.joinToString(separator = "")
        val totalSize = barcode.length

        (1..barcode.length).forEach { size ->
            for (color in 0 until size) {
                var offset = 0
                var forcedColor: Char? = null

                while (offset < totalSize) {
                    val testedColor = barcode.getOrNull(offset + color)
                    if (testedColor != null) {
                        if (testedColor != '?') {
                            if (forcedColor == null) {
                                forcedColor = testedColor
                            } else if (forcedColor != testedColor) {
                                return@forEach
                            }
                        }
                    }
                    offset += size
                }
            }

            return size
        }

        return 0
    }

    val testInput = readInput("04", 2026, testData = true)
    val input = readInput("04", 2026)

    //part1(input).println()
    part2(input).println()

    check(part1(testInput) == 31)
    check(part2(testInput) == 16)
    check(part1(input) == 8139)
    check(part2(input) == 1687)
}
