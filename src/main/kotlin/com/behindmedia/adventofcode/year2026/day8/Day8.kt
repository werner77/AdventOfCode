package com.behindmedia.adventofcode.year2026.day8

import com.behindmedia.adventofcode.common.*
import kotlin.math.sqrt

private fun getGenerationSize(n: Long): Long {
    return (n * (n - 1L)) / 2L
}

private val UPPER_BOUND = sqrt(Long.MAX_VALUE.toDouble()).toLong()

private fun findChar(seed: String, pos: Long): Char {
    val c = seed.length.toLong()
    var target = pos
    if (target < c) {
        return seed[target.toInt()]
    }
    while (target >= c) {
        val n = binarySearch(1L, UPPER_BOUND) { value ->
            target >= c + getGenerationSize(value)
        } ?: error("Could not find generation value")
        val zeroPoint = c + getGenerationSize(n)
        require(zeroPoint <= target)
        val offset = target - zeroPoint
        val source = 2L * (n - 1L) - offset
        require(source < target)
        target = source
    }
    return seed[target.toInt()]
}

private fun producePassword(seed: String, start: Long, length: Long): String {
    // Just recurse back until we are somewhere in the seed.
    val result = StringBuilder()
    for (i in 0 until length) {
        val c = findChar(seed, start + i)
        result.append(c)
    }
    return result.toString()
}

private fun solve(fileName: String, part: Int) {
    val data = read("/2026/$fileName").splitTrimmed("\n").map { it.splitTrimmed(" ", ":").last() }
    val seed = data[0]
    val start = data[1].toLong()
    val length = data[2].toLong()

    val offset = if (part == 1) {
        0L
    } else {
        100000000000000L
    }
    println(producePassword(seed, start - 1L + offset, length))
}

fun main() {
    for (part in 1..2) {
        //solve("day8-sample1.txt", part)
        solve("day8.txt", part)
    }
}
