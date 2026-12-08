package com.behindmedia.adventofcode.year2026.day6

import com.behindmedia.adventofcode.common.*

private fun Iterable<Pair<Long, List<Long>>>.toConnections(): Map<Long, Set<Long>> {
    val result = mutableMapOf<Long, MutableSet<Long>>()
    for ((n1, conn) in this) {
        val s = result.getOrPut(n1) { mutableSetOf() }
        for (n2 in conn) {
            s += n2
            result.getOrPut(n2) { mutableSetOf() }.add(n1)
        }
    }
    return result
}

/**
 * This assumes we start at origin and go only right and down from there
 */
private fun solve(connections: Map<Long, Collection<Long>>): Map<Coordinate, Long> {
    // 1. a corner has two connections
    // 2. edges have three connections
    // 3. middle pieces have four connections

    /*
    - start with a corner
    - continue with 3 connection pieces until a 2 connection piece (second corner)
    - then go down
    - then go left
    - then go up
    - circle inward -> outer piece should always be settled. Outer piece is the piece perpendicular to current direction (left-rotated)
     */

    var node = connections.entries.first { it.value.size == 2 }.key
    var pos = Coordinate(0, 0)
    var direction = Coordinate.up
    val settled = mutableMapOf<Coordinate, Long>()
    val seen = mutableSetOf<Long>()
    var onEdge = true
    while (true) {

        // Mark this node at this position
        settled[pos] = node
        seen += node

        if (settled.size == connections.size) {
            // Done
            break
        }

        val neighbours = connections[node] ?: error("Unconnected node: $pos")
        if (settled.containsKey(pos + direction)) {
            // We need to rotate and switch inward
            direction = direction.rotate(RotationDirection.Right)
            onEdge = false
        } else if (neighbours.size == 2) {
            // Corner: switch direction
            direction = direction.rotate(RotationDirection.Right)
        }

        pos += direction
        node = connections[node]?.first {
            val itsConnections = connections[it] ?: error("Unconnected node: $it")
            if (onEdge) {
                itsConnections.size < 4 && !seen.contains(it)
            } else {
                val outerNode = settled[pos + direction.rotate(RotationDirection.Left)]!!
                itsConnections.size == 4 && !seen.contains(it) && itsConnections.contains(outerNode)
            }
        } ?: error("No neighbours found")
    }
    return settled
}

private fun solve(fileName: String, part: Int) {
    val connections = parseLines("/2026/$fileName") { line ->
        val components = line.split("-")
        require(components.size == 2)
        val id = components[0].toLong()
        val connectedTo = components[1].split(",").map{ it -> it.toLong() }
        id to connectedTo
    }.toConnections()

    val map = solve(connections)
    if (part == 1) {
        val sizeX = map.keys.maxX + 1
        val sizeY = map.keys.maxY + 1
        println(map[Coordinate(sizeX/2, sizeY/2)])
    } else {
        // Position node 1 correctly, and then test which transform will give the correct result
        for (rotationAmount in 0 until 4) {
            for (flip in listOf(false, true)) {
                val transformedMap = map.transform(rotationAmount, flip)
                val c1 = transformedMap.entries.first { it.value == 1L }.key
                val c2 = transformedMap.entries.first { it.value == 2L }.key
                val c3 = transformedMap.entries.first { it.value == 3L }.key
                val offset = Coordinate(47, 30) - c1
                if (c2 + offset == Coordinate(29,59) && c3 + offset == Coordinate(56,35)) {
                    val c2026 = transformedMap.entries.first { it.value == 2026L }.key
                    println(c2026 + offset)
                }
            }
        }
    }
}

private fun Map<Coordinate, Long>.transform(rotationAmount: Int, flip: Boolean) : Map<Coordinate, Long> {
    val result = mutableMapOf<Coordinate, Long>()
    require(rotationAmount in 0 until 4)
    for ((c, v) in this) {
        var c1 = c
        repeat (rotationAmount) {
            c1 = c1.rotate(RotationDirection.Left)
        }
        if (flip) {
            // Flip x coordinate
            c1 = Coordinate(-c1.x, c1.y)
        }
        result[c1] = v
    }
    return result
}

fun main() {
    for (part in 1..2) {
        solve("day6.txt", part)
    }
}
