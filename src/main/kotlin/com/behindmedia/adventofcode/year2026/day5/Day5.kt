package com.behindmedia.adventofcode.year2026.day5

import com.behindmedia.adventofcode.common.*
import kotlin.math.*

private fun solve(fileName: String, part: Int) {
    val data = parseLines("/2026/" + fileName) { line ->
        line
    }
    println(data)
}

fun main() {
    for (part in 1..2) {
        solve("day5-sample1.txt", part)
        solve("day5.txt", part)
    }
}
