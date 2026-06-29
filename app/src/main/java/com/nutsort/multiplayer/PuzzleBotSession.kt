package com.nutsort.multiplayer

import com.nutsort.domain.model.NutSortGame
import com.nutsort.domain.model.Difficulty
import com.nutsort.domain.model.MultiplayerMode
import com.nutsort.domain.model.MultiplayerSession
import com.nutsort.engine.NutSortEngine
import com.nutsort.engine.NutSortGenerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PuzzleBotSession @Inject constructor() {
    private val _session = MutableStateFlow<MultiplayerSession?>(null)
    val session: StateFlow<MultiplayerSession?> = _session.asStateFlow()

    private var playerGame: NutSortGame? = null
    private var botGame: NutSortGame? = null
    private var playerName = "You"
    private val botName = "AI Bot"

    fun start(player: String, difficulty: Difficulty, seed: Long = System.currentTimeMillis()) {
        playerName = player
        val level = NutSortGenerator.generate(seed, 1, difficulty)
        val game = NutSortEngine.createInitialGame(level)
        playerGame = game
        botGame = game
        _session.value = MultiplayerSession(
            mode = MultiplayerMode.SAME_DEVICE,
            localPlayerName = playerName,
            remotePlayerName = botName,
            activePlayerName = playerName,
            isActive = true,
            seed = seed,
            difficulty = difficulty
        )
    }

    fun getPlayerGame(): NutSortGame? = playerGame

    fun applyPlayerBoltClick(boltId: Int): NutSortGame? = applyPlayerTubeClick(boltId)

    fun applyPlayerTubeClick(tubeId: Int): NutSortGame? {
        val game = playerGame ?: return null
        val updated = NutSortEngine.onBoltSelected(game, tubeId)
        playerGame = updated
        botGame = updated
        return updated
    }

    fun applyBotMove(): NutSortGame? {
        val game = botGame ?: return null
        val hint = NutSortEngine.getHintMove(game) ?: return game
        var updated = NutSortEngine.onBoltSelected(game, hint.first)
        if (updated.selectedTubeId != null) {
            updated = NutSortEngine.onBoltSelected(updated, hint.second)
        }
        playerGame = updated
        botGame = updated
        val session = _session.value
        if (session != null) {
            _session.value = session.copy(
                remoteScore = session.remoteScore + if (updated.isCompleted) 1 else 0,
                activePlayerName = playerName
            )
        }
        return updated
    }

    fun onPlayerWon() {
        val session = _session.value ?: return
        _session.value = session.copy(
            localScore = session.localScore + 1,
            activePlayerName = playerName
        )
        startNewRound(session)
    }

    fun onBotWon() {
        val session = _session.value ?: return
        _session.value = session.copy(
            remoteScore = session.remoteScore + 1,
            activePlayerName = playerName
        )
        startNewRound(session)
    }

    private fun startNewRound(session: MultiplayerSession) {
        val newSeed = session.seed + session.localScore + session.remoteScore
        val level = NutSortGenerator.generate(newSeed, session.localScore + session.remoteScore + 1, session.difficulty)
        val game = NutSortEngine.createInitialGame(level)
        playerGame = game
        botGame = game
    }

    fun isBotThinking(): Boolean = false

    fun end() {
        _session.value = null
        playerGame = null
        botGame = null
    }
}
