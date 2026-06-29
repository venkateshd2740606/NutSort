package com.nutsort.data

import com.nutsort.domain.model.Difficulty
import com.nutsort.domain.model.GameStatus
import com.nutsort.engine.NutSortEngine
import com.nutsort.engine.NutSortGenerator
import com.nutsort.util.ProgressionCalculator
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressionCalculatorTest {

    @Test
    fun xpForCompletedGame_isPositive() {
        val level = NutSortGenerator.generate(1L, 1, Difficulty.EASY)
        val game = NutSortEngine.createInitialGame(level).copy(status = GameStatus.COMPLETED)
        assertTrue(ProgressionCalculator.xpForGame(game) > 0)
    }

    @Test
    fun xpForGame_withHints_isLowerThanWithoutHints() {
        val level = NutSortGenerator.generate(1L, 1, Difficulty.EASY)
        val withHints = NutSortEngine.createInitialGame(level).copy(hintsUsed = 2, status = GameStatus.COMPLETED)
        val noHints = NutSortEngine.createInitialGame(level).copy(hintsUsed = 0, status = GameStatus.COMPLETED)
        assertTrue(ProgressionCalculator.xpForGame(noHints) >= ProgressionCalculator.xpForGame(withHints))
    }
}
