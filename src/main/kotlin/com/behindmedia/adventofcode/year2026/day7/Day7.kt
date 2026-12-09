package com.behindmedia.adventofcode.year2026.day7

import com.behindmedia.adventofcode.common.Coordinate
import com.behindmedia.adventofcode.common.Z3Scope
import com.behindmedia.adventofcode.common.parseLines
import com.behindmedia.adventofcode.common.splitTrimmed
import com.behindmedia.adventofcode.common.z3
import java.util.*
import kotlin.math.roundToInt

/*
A is at 10606,13707
B is +17,-161 from A
C is -91,+60 from D
E is at 10379,13888
G is +0,-0 from H
SHOVEL is between F and C
F is at 9960,13817
D is between E and B
 */

private val pattern1 = """([A-Za-z]+) is at ([\-+]?\d+,[\-+]?\d+)""".toRegex()
private val pattern2 = """([A-Za-z]+) is ([\-+]?\d+,[\-+]?\d+) from ([A-Za-z]+)""".toRegex()
private val pattern3 = """([A-Za-z]+) is between ([A-Za-z]+) and ([A-Za-z]+)""".toRegex()

private sealed class Instruction(val id: String = UUID.randomUUID().toString()) {

    abstract val order: Int

    companion object {
        operator fun invoke(instruction: String): Instruction {

            for ((i, pattern) in listOf(pattern1, pattern2, pattern3).withIndex()) {
                val matchResult = pattern.matchEntire(instruction) ?: continue
                val item = matchResult.groupValues[1]
                return when (i) {
                    0 -> {
                        val (x, y) = matchResult.groupValues[2].splitTrimmed(",")
                        Absolute(item, Coordinate(x.toInt(), y.toInt()))
                    }

                    1 -> {
                        val (x, y) = matchResult.groupValues[2].splitTrimmed(",")
                        val a = matchResult.groupValues[3]
                        Relative(item, a, Coordinate(x.toInt(), y.toInt()))
                    }

                    2 -> {
                        val a = matchResult.groupValues[2]
                        val b = matchResult.groupValues[3]
                        Between(item, a, b)
                    }

                    else -> error("Unexpected pattern $pattern")
                }
            }
            error("Invalid instruction $instruction")
        }
    }

    abstract val item: String

    data class Absolute(override val item: String, val point: Coordinate) : Instruction() {
        override val order: Int
            get() = 1

        override fun addTo(scope: Z3Scope) {
            with(scope) {
                assert(vec2(item) eq vec2(point))
            }
        }
    }

    data class Relative(override val item: String, val a: String, val offset: Coordinate) : Instruction() {
        override val order: Int
            get() = 2

        override fun addTo(scope: Z3Scope) {
            with(scope) {
                assert(vec2(item) eq (vec2(a) + vec2(offset)))
            }
        }
    }

    data class Between(override val item: String, val a: String, val b: String) : Instruction() {
        override val order: Int
            get() = 3

        override fun addTo(scope: Z3Scope) {
            with(scope) {
                assert(vec2(item) eq ((vec2(a) + vec2(b)) * real(0.5)))
            }
        }
    }

    abstract fun addTo(scope: Z3Scope)
}

private fun solve(fileName: String, part: Int) {
    val data = parseLines("/2026/$fileName") { line ->
        Instruction.invoke(line)
    }

    z3 {
        for (instruction in data) {
            instruction.addTo(this)
        }

        val solution = solve() ?: error("No solution")
        val name = if (part == 1) {
            "SHOVEL"
        } else {
            "X"
        }
        val (x, y) = solution.getVec2(name)
        println("${x.roundToInt()},${y.roundToInt()}")
    }
}

fun main() {
    for (part in 1..2) {
        solve("day7.txt", part)
    }
}
