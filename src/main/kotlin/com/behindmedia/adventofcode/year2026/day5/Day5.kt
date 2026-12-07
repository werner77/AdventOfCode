package com.behindmedia.adventofcode.year2026.day5

import com.behindmedia.adventofcode.common.*

private sealed class Button {

    companion object {
        operator fun invoke(string: String): Button {
            val raw = string.trim().substring(1, string.length - 1)
            return if (raw.startsWith("*")) {
                Multiply(raw.substring(1).toLong())
            } else if (raw.startsWith("/")) {
                Divide(raw.substring(1).toLong())
            } else if (raw.startsWith("oc")) {
                Octal
            } else if (raw.startsWith("bk")) {
                Backspace
            } else {
                val components = raw.split("->")
                if (components.size > 1) {
                    Replace(components[0].toLong(), components[1].toLong())
                } else {
                    Append(raw.toLong())
                }
            }
        }
    }

    abstract fun operate(value: Long): Long

    data class Append(val operand: Long) : Button() {
        override fun operate(value: Long): Long {
            return if (value == 0L) {
                operand
            } else {
                value * 10L + operand
            }
        }
    }

    data class Multiply(val operand: Long) : Button() {
        override fun operate(value: Long): Long {
            return value * operand
        }
    }

    data class Divide(val operand: Long) : Button() {
        override fun operate(value: Long): Long {
            return value / operand
        }
    }

    data class Replace(private val i: Long, private val j: Long) : Button() {
        override fun operate(value: Long): Long {
            var result = 0L
            var current = value
            var power = 1L
            while (true) {
                // Get the digit at this position
                val digit = current % 10L
                val replacement = if (digit == i) {
                    j
                } else {
                    digit
                }
                result += (replacement * power)
                current /= 10L
                if (current == 0L) break
                power *= 10L
            }
            return result
        }
    }

    data object Octal : Button() {
        override fun operate(value: Long): Long {
            var octalNumber = 0L
            var i = 1
            var decimalNumber = value
            while (decimalNumber > 0L) {
                val r = decimalNumber % 8
                octalNumber += r * i
                decimalNumber /= 8
                i *= 10
            }
            return octalNumber
        }
    }

    data object Backspace : Button() {
        override fun operate(value: Long): Long {
            return value / 10L
        }
    }
}

private fun recurse1(buttons: List<Button>, left: Int, value: Long, seen: MutableSet<Long>) {
    seen += value
    if (left == 0) {
        return
    }
    for (b in buttons) {
        val newValue = b.operate(value)
        recurse1(buttons, left - 1, newValue, seen)
    }
}

private fun recurse2(buttons: List<Button>, value: Long, seen: MutableSet<Long>) {
    if (!seen.add(value)) {
        return
    }
    for (b in buttons) {
        val newValue = b.operate(value)
        if (newValue < 10_000L) {
            recurse2(buttons, newValue, seen)
        }
    }
}

private fun solve(fileName: String, part: Int) {
    val buttons = read("/2026/$fileName").splitTrimmed(" ").filter{ it -> it.isNotEmpty() }.map { line ->
        Button.invoke(line)
    }
    val seen = mutableSetOf<Long>()
    if (part == 1) {
        recurse1(buttons, 3, 0L, seen)
    } else {
        recurse2(buttons, 0L, seen)
    }
    println(seen.sum())
}

fun main() {
    for (part in 1..2) {
        solve("day5-sample1.txt", part)
        solve("day5.txt", part)
    }
}
