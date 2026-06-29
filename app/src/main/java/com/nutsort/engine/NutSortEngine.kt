package com.nutsort.engine

import androidx.compose.ui.graphics.Color
import com.nutsort.domain.model.NutSortGame
import com.nutsort.domain.model.NutSortLevel
import com.nutsort.domain.model.GameStatus

object NutSortPalette {
    val nutColors: List<Color> = listOf(
        Color(0xFFEF5350),
        Color(0xFF42A5F5),
        Color(0xFF66BB6A),
        Color(0xFFFFA726),
        Color(0xFFAB47BC),
        Color(0xFF26A69A),
        Color(0xFF5C6BC0),
        Color(0xFFEC407A),
        Color(0xFF8D6E63),
        Color(0xFF78909C)
    )

    fun colorForIndex(index: Int): Color = nutColors[index % nutColors.size]
}

object NutSortEngine {

    fun createInitialGame(level: NutSortLevel): NutSortGame = NutSortGame(
        level = level,
        tubes = level.initialTubes.map { it.toList() }
    )

    fun topNut(bolt: List<Int>): Int? = bolt.lastOrNull()

    fun topColor(bolt: List<Int>): Int? = topNut(bolt)

    fun moveCount(game: NutSortGame, fromBolt: Int, toBolt: Int): Int = pourCount(game, fromBolt, toBolt)

    fun pourCount(game: NutSortGame, from: Int, to: Int): Int {
        val fromBolt = game.tubes.getOrNull(from) ?: return 0
        val toBolt = game.tubes.getOrNull(to) ?: return 0
        if (fromBolt.isEmpty() || from == to) return 0
        if (toBolt.size >= game.level.tubeCapacity) return 0
        val top = fromBolt.last()
        if (toBolt.isNotEmpty() && toBolt.last() != top) return 0
        var count = 0
        var idx = fromBolt.lastIndex
        while (idx >= 0 &&
            fromBolt[idx] == top &&
            toBolt.size + count < game.level.tubeCapacity
        ) {
            count++
            idx--
        }
        return count
    }

    fun canMove(game: NutSortGame, fromBolt: Int, toBolt: Int): Boolean =
        pourCount(game, fromBolt, toBolt) > 0

    fun canPour(game: NutSortGame, from: Int, to: Int): Boolean = canMove(game, from, to)

    fun move(game: NutSortGame, fromBolt: Int, toBolt: Int): NutSortGame = pour(game, fromBolt, toBolt)

    fun pour(game: NutSortGame, from: Int, to: Int): NutSortGame {
        val count = pourCount(game, from, to)
        if (count <= 0) return game

        val tubes = game.tubes.map { it.toMutableList() }.toMutableList()
        repeat(count) {
            val nut = tubes[from].removeAt(tubes[from].lastIndex)
            tubes[to].add(nut)
        }
        val won = isWon(tubes, game.level)
        return game.copy(
            tubes = tubes.map { it.toList() },
            selectedTubeId = null,
            moves = game.moves + 1,
            status = if (won) GameStatus.COMPLETED else game.status,
            completedAt = if (won) System.currentTimeMillis() else game.completedAt,
            lastPlayedAt = System.currentTimeMillis()
        )
    }

    fun onBoltSelected(game: NutSortGame, boltId: Int): NutSortGame = onTubeSelected(game, boltId)

    fun onTubeSelected(game: NutSortGame, tubeId: Int): NutSortGame {
        if (tubeId !in game.tubes.indices) return game
        val selected = game.selectedTubeId
        if (selected == null) {
            if (game.tubes[tubeId].isEmpty()) return game
            return game.copy(selectedTubeId = tubeId, lastPlayedAt = System.currentTimeMillis())
        }
        if (selected == tubeId) {
            return game.copy(selectedTubeId = null, lastPlayedAt = System.currentTimeMillis())
        }
        if (canPour(game, selected, tubeId)) {
            return pour(game, selected, tubeId)
        }
        return if (game.tubes[tubeId].isEmpty()) {
            game.copy(selectedTubeId = null, lastPlayedAt = System.currentTimeMillis())
        } else {
            game.copy(selectedTubeId = tubeId, lastPlayedAt = System.currentTimeMillis())
        }
    }

    fun isWon(tubes: List<List<Int>>, level: NutSortLevel): Boolean =
        tubes.all { bolt -> bolt.isEmpty() || bolt.distinct().size == 1 }

    fun isWon(game: NutSortGame): Boolean = isWon(game.tubes, game.level)

    fun getHintMove(game: NutSortGame): Pair<Int, Int>? {
        if (isWon(game)) return null
        for (from in game.tubes.indices) {
            if (game.tubes[from].isEmpty()) continue
            for (to in game.tubes.indices) {
                if (from == to) continue
                if (canPour(game, from, to)) return from to to
            }
        }
        return null
    }

    fun applyHint(game: NutSortGame): NutSortGame {
        val hint = getHintMove(game) ?: return game
        return pour(game, hint.first, hint.second).copy(hintsUsed = game.hintsUsed + 1)
    }

    fun validateLevel(level: NutSortLevel): Boolean {
        if (level.initialTubes.isEmpty() || level.colorCount <= 0) return false
        val game = createInitialGame(level)
        if (isWon(game)) return false
        return solve(game) != null
    }

    fun solve(game: NutSortGame): List<Pair<Int, Int>>? {
        if (isWon(game)) return emptyList()

        data class Node(val state: NutSortGame, val path: List<Pair<Int, Int>>)

        val visited = mutableSetOf(boltStateKey(game.tubes))
        val queue = ArrayDeque<Node>()
        queue.add(Node(game, emptyList()))

        while (queue.isNotEmpty()) {
            val (current, path) = queue.removeFirst()
            if (isWon(current)) return path

            for (from in current.tubes.indices) {
                for (to in current.tubes.indices) {
                    if (from == to || !canPour(current, from, to)) continue
                    val next = pour(current, from, to)
                    val key = boltStateKey(next.tubes)
                    if (key in visited) continue
                    visited.add(key)
                    queue.add(Node(next, path + (from to to)))
                }
            }
            if (visited.size > 8000) return null
        }
        return null
    }

    private fun boltStateKey(tubes: List<List<Int>>): String =
        tubes.joinToString("|") { it.joinToString(",") }

    fun optimalMoveCount(game: NutSortGame): Int =
        solve(createInitialGame(game.level))?.size ?: game.moves.coerceAtLeast(1)
}
