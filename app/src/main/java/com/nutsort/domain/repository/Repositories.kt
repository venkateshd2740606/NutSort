package com.nutsort.domain.repository

import com.nutsort.domain.model.Achievement
import com.nutsort.domain.model.ChallengeRecord
import com.nutsort.domain.model.ChallengeType
import com.nutsort.domain.model.NutSortGame
import com.nutsort.domain.model.NutSortLevel
import com.nutsort.domain.model.Difficulty
import com.nutsort.domain.model.EconomyState
import com.nutsort.domain.model.PuzzleProfile
import com.nutsort.domain.model.UserStats
import kotlinx.coroutines.flow.Flow

interface GameRepository {
    suspend fun createNewGame(difficulty: Difficulty, levelNumber: Int): NutSortGame
    suspend fun createGameFromSeed(seed: Long, levelNumber: Int, difficulty: Difficulty): NutSortGame
    suspend fun createTutorialGame(tutorialIndex: Int): NutSortGame?
    suspend fun createEndlessGame(wave: Int): NutSortGame
    suspend fun saveGame(game: NutSortGame): Long
    suspend fun getGame(gameId: Long): NutSortGame?
    suspend fun getInProgressGame(): NutSortGame?
    fun observeInProgressGame(): Flow<NutSortGame?>
    suspend fun completeGame(game: NutSortGame): NutSortGame
    suspend fun abandonGame(gameId: Long)
    suspend fun getLevel(seed: Long, levelNumber: Int, difficulty: Difficulty): NutSortLevel
}

interface ChallengeRepository {
    suspend fun getChallenge(type: ChallengeType, key: String): ChallengeRecord?
    suspend fun createChallenge(type: ChallengeType, key: String, difficulty: Difficulty): ChallengeRecord
    suspend fun resolveActiveChallenge(type: ChallengeType): ChallengeRecord
    fun observeActiveChallenge(type: ChallengeType): Flow<ChallengeRecord?>
    suspend fun completeChallenge(record: ChallengeRecord, timeSeconds: Long, moves: Int): ChallengeRecord
    fun observeChallengeHistory(type: ChallengeType): Flow<List<ChallengeRecord>>
    suspend fun getCurrentStreak(type: ChallengeType): Int
    suspend fun getChallengeGame(record: ChallengeRecord): NutSortGame
}

interface ProgressionRepository {
    fun observeStats(): Flow<UserStats>
    suspend fun getStats(): UserStats
    suspend fun updateStatsAfterGame(game: NutSortGame)
    suspend fun grantChallengeRewards(rewardCoins: Int, rewardXp: Int)
    fun observePuzzleProfile(): Flow<PuzzleProfile>
    suspend fun getPuzzleProfile(): PuzzleProfile
    fun observeAchievements(): Flow<List<Achievement>>
    suspend fun checkAndUnlockAchievements(
        game: NutSortGame,
        sameDevicePlayed: Boolean = false
    ): List<Achievement>
    fun observeEconomy(): Flow<EconomyState>
    suspend fun getEconomy(): EconomyState
    suspend fun spendCoins(amount: Int): Boolean
    suspend fun earnCoins(amount: Int)
    suspend fun unlockTheme(themeId: String): Boolean
}

interface PreferencesRepository {
    fun getUserPreferences(): Flow<com.nutsort.domain.model.UserPreferences>
    suspend fun updatePreferences(transform: (com.nutsort.domain.model.UserPreferences) -> com.nutsort.domain.model.UserPreferences)
    suspend fun getCampaignLevel(difficulty: Difficulty): Int
    suspend fun advanceCampaignLevel(difficulty: Difficulty): Int
}
