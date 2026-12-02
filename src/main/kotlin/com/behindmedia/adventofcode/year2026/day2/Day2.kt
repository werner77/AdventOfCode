package com.behindmedia.adventofcode.year2026.day2

import com.behindmedia.adventofcode.common.*
import kotlin.math.*

private const val PATTERN = "roygbv"

private fun dist(start: Char, end: Char): Int {
    val pos1 = PATTERN.indexOf(start)
    val pos2 = PATTERN.indexOf(end)
    return if (pos2 > pos1) {
        pos2 - pos1
    } else {
        pos2 + PATTERN.length - pos1
    }
}

private fun solve(fileName: String, part: Int) {
    val data = read("/2026/$fileName").trim()
    var total = 0
    var current = 'r'
    if (part == 1) {
        for (c in data) {
            val steps = dist(current, c)
            total += steps
            current = c
        }
    } else {
        val countMap = data.asIterable().toCountMap()
        for (i in PATTERN.indices) {
            val p = PATTERN[(PATTERN.length - i) % PATTERN.length]
            val count = countMap[p]
            if (count > 0) {
                if (count > 1) {
                    total += PATTERN.length * (count - 1)
                }
                total += dist(current, p)
                current = p
            }
        }
    }
    println(total)
}

fun main() {
    for (part in 1..2) {
        solve("day2-sample$part.txt", part)
        solve("day2.txt", part)
    }
}
