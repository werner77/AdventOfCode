package com.behindmedia.adventofcode.year2026.day4

import com.behindmedia.adventofcode.common.*

private fun checkPossible(line: String, offset: Int, modulo: Int): Boolean {
    val c = line[offset]
    var seenChar = if (c == '?') {
        null
    } else {
        c
    }
    var pos = offset + modulo
    while (pos < line.length) {
        if (line[pos] != '?' && line[pos] != seenChar) {
            if (seenChar != null) {
                return false
            }
            seenChar = line[pos]
        }
        pos += modulo
    }
    return true
}

private fun check(line: String, length: Int): Boolean {
    for (index in 0 until length) {
        if (!checkPossible(line, index, length)) {
            return false
        }
    }
    return true
}

private fun solve(line: String): Int {
    for (l in 1 until line.length) {
        if (check(line, l)) {
            return l
        }
    }
    return line.length
}

private fun solve(fileName: String, part: Int) {
    val data = parseLines("/2026/$fileName") { line ->
        line
    }
    val actualData = if (part == 2) {
        listOf(data.joinToString(""))
    } else {
        data
    }
    val ans = actualData.sumOf { solve(it) }
    println(ans)
}

fun main() {
    for (part in 1..2) {
        solve("day4-sample$part.txt", part)
        solve("day4.txt", part)
    }
}
