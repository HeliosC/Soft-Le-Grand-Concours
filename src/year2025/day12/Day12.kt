package year2025.day12

import println
import readInput
import year2025.day09.DrawPanel
import year2025.day09.HorizontalBorder
import year2025.day09.VerticalBorder
import java.awt.BasicStroke
import java.awt.Color
import java.awt.Graphics
import java.awt.Graphics2D
import java.util.Calendar
import javax.swing.JFrame
import javax.swing.JPanel
import kotlin.math.max
import kotlin.random.Random

data class Shape(
    val data: List<List<Char>>
) {
    enum class Rotation {
        ROTATION_0,
        ROTATION_90,
        ROTATION_180,
        ROTATION_270,
    }

    fun rotate(rotation: Rotation): Shape {
        return Shape(List(data.size) { y ->
            List(data.first().size) { x ->
                when (rotation) {
                    Rotation.ROTATION_0 -> data[y][x]
                    Rotation.ROTATION_90 -> data[2-x][y]
                    Rotation.ROTATION_180 -> data[2-y][2-x]
                    Rotation.ROTATION_270 -> data[x][2-y]
                }
            }
        })
    }

    fun canFit(grid: List<List<Char>>, dimensions : Pair<Int, Int>, x: Int, y: Int): Boolean {
        if (x > dimensions.first - 3 || y > dimensions.second - 3) {
            return false
        }

        data.forEachIndexed { yShape, chars ->
            chars.forEachIndexed { xShape, charShape ->
                if(charShape == '#' && grid[y + yShape][x + xShape] != '.') {
                    return false
                }
            }
        }

        return true
    }
}

typealias Grid = List<List<Char>>

fun Grid.addShape(shape: Shape, x: Int, y: Int): Grid {
    val char = Random.nextInt(Char.MIN_VALUE.code, Char.MAX_VALUE.code).let { code -> if (code == '.'.code) Char.MAX_VALUE.code else code }.toChar()
    return this.map { it.toMutableList() }.toMutableList().also { newGrid ->
        shape.data.forEachIndexed { yShape, shapeChars ->
            shapeChars.forEachIndexed { xShape, shapeChar ->
                if(shapeChar == '#') {
                    newGrid[y + yShape][x + xShape] = char
                }
            }
        }
    }
}

fun Grid.display() {
    println("--------GRID----------")
    this.forEach {
        println(it)
    }
    println("----------------------")

}

data class Region(
    val dimensions : Pair<Int, Int>,
    val shapes: List<Int>
)

fun main() {
    fun parseInput(input: List<String>): Pair<MutableList<Shape>, MutableList<Region>> {
        val shapes: MutableList<Shape> = mutableListOf()
        for (shape in 0..5) {
            shapes.add(Shape(
                input.subList(shape * 5 + 1, shape * 5 + 4).map { it.toList() }
            ))
        }

        val regions: MutableList<Region> = mutableListOf()
        for (region in input.drop(30)) {
            val (dimensions, shapesInRegion) = region.split(": ").let { data ->
                data.first().split('x').map { it.toInt() } to data.last().split(' ').map { it.toInt() }
            }
            regions.add(Region(
                dimensions = dimensions.first() to dimensions.last(),
                shapes = shapesInRegion
            ))
        }

        return shapes to regions
    }

    fun part1(input: List<String>): Int {
        var score = 0

        val (shapes, regions) = parseInput(input)

        regions.forEach { region ->
            val grid: Grid = (0 until region.dimensions.second).map {
                (0 until region.dimensions.first).map {
                    '.'
                }
            }

            if (
                //if not too many # to fit in grid
                shapes.mapIndexed { index, shape ->
                    shape.data.flatten().count { it == '#' } to region.shapes[index]
                }.sumOf { it.first * it.second }
                <= region.dimensions.first * region.dimensions.second

                && nextShape(grid, region.dimensions, -1, 0, region.shapes, shapes)
            ) {
                score++
                //if (score == 100) return 0
            }
        }

        return score
    }

    val testInput = readInput("12", 2025, testData = true)
    val input = readInput("12", 2025)

    part1(input).println()

    check(part1(testInput) == 2)
    check(part1(input) == 531)
}

fun nextShape(grid: Grid, dimensions: Pair<Int, Int>, x: Int, y: Int, remainingShapes: List<Int>, shapes: List<Shape>): Boolean {
    if (remainingShapes.sum() == 0) {
        return true
    }

    val shapeIndex = remainingShapes.indexOfFirst { it != 0 }
    val shape = shapes[shapeIndex]
    val nextShapes = remainingShapes.toMutableList().also { it[shapeIndex]-- }

    Shape.Rotation.entries.forEach { rotation ->
        var newX = x
        var newY = y

        val rotatedShape = shape.rotate(rotation)
        do {
            if (newX < dimensions.first - 1) {
                newX++
            } else if(newY < dimensions.second - 1) {
                newX = 0
                newY++
            } else {
                return@forEach
            }
        } while (!rotatedShape.canFit(grid, dimensions, newX, newY))

        val newGrid = grid.addShape(rotatedShape, newX, newY)

        if (nextShape(newGrid, dimensions, newX, newY, nextShapes, shapes)) {
            return true
        }
    }

    return false
}

fun drawImage(
    grid: Grid
) {
    val frame = JFrame("Day 12")
    frame.defaultCloseOperation = JFrame.EXIT_ON_CLOSE
    frame.setSize(2560, 1440)
    frame.add(DrawPanel(grid))
    frame.isVisible = true
}

class DrawPanel(
    private val grid: Grid
) : JPanel() {
    override fun paintComponent(gr: Graphics) {
        super.paintComponent(gr)

        val g = gr as Graphics2D

        val ratio: Int = height / max(grid.size, grid.first().size)

        grid.forEachIndexed { y, chars ->
            chars.forEachIndexed { x, char ->
                g.color = if (char == '.') {
                    Color.WHITE
                } else {
                    Color(
                        (char.code and 0b1111) * 16,
                        (char.code shr 4 and 0b1111) * 16,
                        (char.code shr 8 and 0b1111) * 16
                    )
                }

                g.fillRect(x*ratio, y*ratio, ratio, ratio)
            }
        }
    }
}
