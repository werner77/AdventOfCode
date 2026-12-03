package com.behindmedia.adventofcode.year2026.day3

import com.behindmedia.adventofcode.common.*
import kotlin.math.*

private fun checkValid(grid: CharGrid, origin: Coordinate, side: Coordinate): Boolean {
    val rotatedSide = Coordinate(-side.y, side.x)
    if (grid.getOrNull(origin + side + rotatedSide) != '#') return false
    if (grid.getOrNull(origin + rotatedSide) != '#') return false
    return true
}

private fun solve(fileName: String, part: Int) {
    val grid = CharGrid(read("/2026/$fileName"))
    var total = 0
    if (part == 1) {
        val sides = listOf(Coordinate.origin, Coordinate.right, Coordinate.down, Coordinate.down + Coordinate.right)
        for (c in grid.coordinateRange) {
            if (grid[c] != '#') continue
            var size = 1
            while (c + Coordinate(size, size) in grid.coordinateRange) {
                // Check all four corners
                if (sides.map { it * size }.all { grid[c + it] == '#' }) {
                    total++
                }
                size++
            }
        }
    } else {
        for (c in grid.coordinateRange) {
            if (grid[c] != '#') continue
            // First corner: only right and down, other corners follow
            for (i in c.x + 1..grid.maxX) {
                for (j in c.y..grid.maxY) {
                    if (grid[Coordinate(i, j)] != '#') continue
                    if (checkValid(grid, c, Coordinate(i, j) - c)) {
                        total++
                    }
                }
            }
        }
    }
    println(total)
}

fun main() {
    for (part in 1..2) {
        solve("day3.txt", part)
    }
}
