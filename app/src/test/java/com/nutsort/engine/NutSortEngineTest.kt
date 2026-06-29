package com.nutsort.engine

import com.nutsort.domain.model.Difficulty
import com.nutsort.network.P2PMessage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NutSortEngineTest {

    @Test
    fun tutorialLevel_isValidAndSolvable() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        assertTrue(NutSortEngine.validateLevel(level))
    }

    @Test
    fun allTutorialLevels_areValid() {
        assertEquals(5, TutorialLevels.all.size)
        TutorialLevels.all.forEach { level ->
            assertTrue("Tutorial level ${level.levelNumber} invalid", NutSortEngine.validateLevel(level))
        }
    }

    @Test
    fun move_updatesBoltState() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        var game = NutSortEngine.createInitialGame(level)
        assertTrue(NutSortEngine.canMove(game, 0, 2))
        game = NutSortEngine.move(game, 0, 2)
        assertEquals(1, game.moves)
        assertTrue(game.tubes[2].isNotEmpty())
    }

    @Test
    fun solveTutorial_completesGame() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        var game = NutSortEngine.createInitialGame(level)
        val solution = NutSortEngine.solve(game)!!
        solution.forEach { (from, to) ->
            game = NutSortEngine.move(game, from, to)
        }
        assertTrue(NutSortEngine.isWon(game))
    }

    @Test
    fun generatedLevel_isValid() {
        val level = NutSortGenerator.generate(12345L, 1, Difficulty.EASY)
        assertTrue(NutSortEngine.validateLevel(level))
    }

    @Test
    fun boltSelection_movesWhenSecondBoltSelected() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        var game = NutSortEngine.createInitialGame(level)
        game = NutSortEngine.onBoltSelected(game, 0)
        assertEquals(0, game.selectedTubeId)
        game = NutSortEngine.onBoltSelected(game, 2)
        assertEquals(1, game.moves)
    }

    @Test
    fun generator_sameSeed_producesSameLevel() {
        val a = NutSortGenerator.generate(999L, 5, Difficulty.MEDIUM)
        val b = NutSortGenerator.generate(999L, 5, Difficulty.MEDIUM)
        assertEquals(a.initialTubes, b.initialTubes)
    }

    @Test
    fun hint_returnsOneMove() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        val game = NutSortEngine.createInitialGame(level)
        val hint = NutSortEngine.getHintMove(game)
        assertNotNull(hint)
        val afterHint = NutSortEngine.applyHint(game)
        assertEquals(1, afterHint.hintsUsed)
        assertEquals(1, afterHint.moves)
    }

    @Test
    fun p2pMovePayload_roundTripsBoltIndices() {
        val message = P2PMessage.boltMove(1, 3)
        val parsed = P2PMessage.parseBoltMove(message.movePayload)
        assertEquals(1 to 3, parsed)
    }

    @Test
    fun p2pMovePayload_rejectsInvalidFormat() {
        assertNull(P2PMessage.parseBoltMove("tube:1"))
        assertNull(P2PMessage.parseBoltMove("move:bad:1"))
    }
}
