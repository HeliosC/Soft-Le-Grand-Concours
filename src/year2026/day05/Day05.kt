package year2026.day05

import println
import readInput
import kotlin.math.pow

private sealed interface Button {
    fun press(screen: Long): Long

    data class Display(val number: Int): Button {
        override fun press(screen: Long): Long =
            10 * screen + number
    }

    data class Multiply(val by: Int): Button {
        override fun press(screen: Long): Long =
            screen * by
    }

    data class Divide(val by: Int): Button {
        override fun press(screen: Long): Long =
            screen / by
    }

    data class Replace(val number: Int, val by: Int): Button {
        override fun press(screen: Long): Long =
            screen.toString().replace(number.toString(), by.toString()).toLong()
    }

    object Oct: Button {
        override fun press(screen: Long): Long {
            var maxPower = 0
            var mScreen = screen
            while (mScreen >= 8) {
                maxPower++
                mScreen /= 8
            }

            mScreen = screen
            var octScreen: Long = 0
            for (power in maxPower downTo 1) {
                val digit = mScreen / 8.0.pow(power).toLong()
                mScreen %= 8.0.pow(power).toLong()
                octScreen += digit * 10.0.pow(power).toLong()
            }
            octScreen += mScreen

            return octScreen
        }
    }

    object Backspace: Button {
        override fun press(screen: Long): Long =
            screen / 10
    }
}

fun main() {
    fun parseInput(input: String): List<Button> {
        return input.split(' ').map { button ->
            when {
                button.length == 3 -> Button.Display(button[1].digitToInt())
                button[1] == '*' -> Button.Multiply(button[2].digitToInt())
                button[1] == '/' -> Button.Divide(button[2].digitToInt())
                button[3] == '>' -> Button.Replace(button[1].digitToInt(), button[4].digitToInt())
                button[1] == 'o' -> Button.Oct
                button[1] == 'b' -> Button.Backspace
                else -> throw Exception("Input cannot be parsed as a button")
            }
        }
    }

    fun generateButtons(buttonsNumber: Int, buttons: List<Int>, size: Int, callback: (buttons: List<Int>) -> Unit) {
        if (buttons.isNotEmpty()) {
            callback(buttons)
        }

        if (buttons.size == size) {
            return
        }

        for (button in 0 until buttonsNumber) {
            generateButtons(buttonsNumber, buttons + button, size, callback)
        }
    }

    fun part1(input: List<String>): Long {
        val buttons = parseInput(input.first())
        val results = sortedSetOf<Long>()

        generateButtons(buttons.size, listOf(), 3) { sequence ->
            var screen: Long = 0
            sequence.map { buttons[it] }.forEach {
                screen = it.press(screen)

            }

            results.add(screen)
        }

        return results.sum()
    }

    fun part2(input: List<String>): Long {
        val buttons = parseInput(input.first())
        val results = sortedSetOf<Long>(0)

        var numbersToTest = listOf<Long>(0)
        while (numbersToTest.isNotEmpty()) {
            val futureNumbersToTest = mutableListOf<Long>()

            numbersToTest.forEach { number ->
                buttons.forEach { button ->
                    val result = button.press(number)
                    if (result < 10000 && result !in results) {
                        results.add(result)
                        futureNumbersToTest.add(result)
                    }
                }
            }

            numbersToTest = futureNumbersToTest
        }

        return results.sum()
    }

    val testInput = readInput("05", 2026, testData = true)
    val input = readInput("05", 2026)

    //part1(input).println()
    part2(input).println()

    check(part1(testInput) == 4268L)
    check(part2(testInput) == 35332647L)
    check(part1(input) == 18957L)
    check(part2(input) == 40767683L)
}
