@file:Suppress("SpellCheckingInspection")

package year2025.day10

import println
import readInput

data class Machine(
    val buttons: Map<Int, Boolean>,
    val schematics: List<List<Int>>,
    val joltages: List<Int>
)

fun main() {
    fun parseInput(input: List<String>): List<Machine> =
        input.map { machine ->
            machine.split(Regex("(] )|( \\{)")).let { (buttons, schematics, joltages) ->
                Machine(
                    buttons.drop(1).withIndex().associate { it.index to (it.value == '#') },
                    schematics.split(" ").map { sch -> sch.substring(1, sch.lastIndex).split(',').map { it.toInt() } },
                    joltages.dropLast(1).split(',').map { it.toInt() }
                )
            }
        }

    fun part1(input: List<String>): Int {
        val machines: List<Machine> = parseInput(input)
        var score = 0

        machines.forEach { machine ->
            var fewestSolveSize = Int.MAX_VALUE
            iterateSchematics(listOf(), machine.schematics) { schematics ->
                val buttonStates = mutableMapOf<Int, Boolean>()

                schematics.forEach { schematic ->
                    schematic.forEach { button ->
                        buttonStates[button] = !buttonStates.getOrDefault(button, false)
                    }
                }

                if(
                    machine.buttons.all { (button, isActive) ->
                        buttonStates.getOrDefault(button, false) == isActive
                    }
                ) {
                    if (schematics.size < fewestSolveSize) {
                        fewestSolveSize = schematics.size
                    }
                }
            }

            score += fewestSolveSize
        }

        return score
    }


    fun part2(input: List<String>): Int {
        val machines: List<Machine> = parseInput(input)
        var score = 0

        machines.forEachIndexed { index, machine ->
            println("MACHINE $index $machine")
            var fewestSolveSize = Int.MAX_VALUE
            var fewestSolve = emptyList<Int>()

            prout(
                machine = machine,
                remainingSchematics = machine.schematics.withIndex().toList(),
                currentJoltages = machine.joltages.map { 0 },
                currentSchematicUsage = machine.schematics.map { 0 },
                button = 0
            ) {
                /*println("----------------FINI--------------")
                println(it)*/
                val solveSize = it.sum()
                if (solveSize < fewestSolveSize) {
                    fewestSolveSize = solveSize
                    fewestSolve = it
                }
            }

            println("$fewestSolve $fewestSolveSize")
            score += fewestSolveSize
        }

        return score
    }

    val testInput = readInput("10", 2025, testData = true)
    val input = readInput("10", 2025)

    //part1(input).println()
    part2(testInput).println()

    check(part1(testInput) == 7)
    //check(part2(testInput) == 33)
    check(part1(input) == 459)
    //check(part2(input) == 0)
}

fun iterateSchematics(current: List<List<Int>>, next: List<List<Int>>, callback: (List<List<Int>>) -> Unit) {
    next.forEachIndexed { index, nextSchematic ->
        val new = current + listOf(nextSchematic)
        callback(new)
        iterateSchematics(new, next.drop(index + 1), callback)
    }
}


fun distributeJotlage(quantity: Int, slots: List<Int>, slotsFilled: Int, callback: (List<Int>) -> Unit) {
    if (quantity == 0) {
        callback(slots)
        return
    }

    for (slot in slotsFilled..slots.lastIndex) {
        slots.toMutableList().also { newSlots ->
            newSlots[slot] += 1
            distributeJotlage(quantity - 1, newSlots, slot, callback)
        }
    }
}

fun prout(machine: Machine, remainingSchematics: List<IndexedValue<List<Int>>>, currentJoltages: List<Int>, currentSchematicUsage: List<Int>, button: Int, callback: (List<Int>) -> Unit): Unit {
    if (button >= machine.buttons.size) {
        callback(currentSchematicUsage)
        return
    }



    val remainingSchematicsWithButton = remainingSchematics.filter { button in it.value }

    if (
        remainingSchematics.filterNot { it in remainingSchematicsWithButton }.map { it.value }.flatten().toSet().let { schButtons ->
            //schButtons.any { it < button + 1 } || ((button + 2)..currentJoltages.lastIndex).any { it !in schButtons }
            schButtons.any { it == button } //|| ((button + 2)..currentJoltages.lastIndex).any { it !in schButtons }
        }
    ) {
        /*println("********** RETURN *********")
        println(button)
        println(remainingSchematics.map { it.value })
        println(remainingSchematics.filterNot { it in remainingSchematicsWithButton }.map { it.value })
        println(((button + 1)..currentJoltages.lastIndex))*/
        return
    }

    if (
        currentJoltages.withIndex().any { it.value > machine.joltages[it.index] }
    ) {
    //if(currentJoltages[button] > machine.joltages[button]) {
        /*println("********** RETURN *********")
        println(currentJoltages)
        println(currentSchematicUsage)*/
        return
    }

    if (machine.joltages[button] - currentJoltages[button] - remainingSchematicsWithButton.size < 0) {
        return
    }

//    distributeJotlage(machine.joltages[button] - currentJoltages[button], remainingSchematicsWithButton.map { 0 }, 0) { subSchematicUsage ->
    distributeJotlage(machine.joltages[button] - currentJoltages[button] - remainingSchematicsWithButton.size, remainingSchematicsWithButton.map { 1 }, 0) { subSchematicUsage ->
        val newJoltages = currentJoltages.toMutableList()
        val newSchematicUsage = currentSchematicUsage.toMutableList()

        //println("subSchematicUsage $subSchematicUsage")

        subSchematicUsage.mapIndexed { subIndex, usage ->
            val index = remainingSchematicsWithButton[subIndex].index
            newSchematicUsage[index] += usage

            for (buttonUsed in remainingSchematicsWithButton[subIndex].value) {
                newJoltages[buttonUsed] += usage
            }
        }

        prout(
            machine = machine,
            remainingSchematics = remainingSchematics.filterNot { it in remainingSchematicsWithButton },
            currentJoltages = newJoltages,
            currentSchematicUsage = newSchematicUsage,
            button = button + 1,
            callback = callback
        )
    }
}
