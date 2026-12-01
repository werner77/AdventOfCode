package com.behindmedia.adventofcode.year2026.day1

import com.behindmedia.adventofcode.common.*
import kotlin.math.*

private fun solve(fileName: String, part: Int) {
    val data = parseLines("/2026/$fileName") { line ->
        line.trim().toInt()
    }
    val countMap = defaultMutableMapOf<Int, Int> { 0 }
    for (line in data) {
        countMap[line]++
    }
    val sortedEntries = if (part == 1) {
        countMap.entries.sortedByDescending { it.value }
    } else {
        countMap.entries.sortedBy { it.value }
    }
    println(sortedEntries.take(3).productOf { it.key })
}

fun main() {
    for (part in 1..2) {
        solve("day1-sample1.txt", part)
        solve("day1.txt", part)
    }
}
