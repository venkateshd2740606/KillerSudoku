package com.killersudoku.domain.repository

import com.killersudoku.domain.model.Achievement
import com.killersudoku.domain.model.ChallengeRecord
import com.killersudoku.domain.model.ChallengeType
import com.killersudoku.domain.model.KillerSudokuGame
import com.killersudoku.domain.model.KillerSudokuLevel
import com.killersudoku.domain.model.Difficulty
import com.killersudoku.domain.model.EconomyState
import com.killersudoku.domain.model.PuzzleProfile
import com.killersudoku.domain.model.UserStats
import kotlinx.coroutines.flow.Flow

interface GameRepository {
    suspend fun createNewGame(difficulty: Difficulty, levelNumber: Int): KillerSudokuGame
    suspend fun createGameFromSeed(seed: Long, levelNumber: Int, difficulty: Difficulty): KillerSudokuGame
    suspend fun createTutorialGame(tutorialIndex: Int): KillerSudokuGame?
    suspend fun createEndlessGame(wave: Int): KillerSudokuGame
    suspend fun saveGame(game: KillerSudokuGame): Long
    suspend fun getGame(gameId: Long): KillerSudokuGame?
    suspend fun getInProgressGame(): KillerSudokuGame?
    fun observeInProgressGame(): Flow<KillerSudokuGame?>
    suspend fun completeGame(game: KillerSudokuGame): KillerSudokuGame
    suspend fun abandonGame(gameId: Long)
    suspend fun getLevel(seed: Long, levelNumber: Int, difficulty: Difficulty): KillerSudokuLevel
}

interface ChallengeRepository {
    suspend fun getChallenge(type: ChallengeType, key: String): ChallengeRecord?
    suspend fun createChallenge(type: ChallengeType, key: String, difficulty: Difficulty): ChallengeRecord
    suspend fun resolveActiveChallenge(type: ChallengeType): ChallengeRecord
    fun observeActiveChallenge(type: ChallengeType): Flow<ChallengeRecord?>
    suspend fun completeChallenge(record: ChallengeRecord, timeSeconds: Long, moves: Int): ChallengeRecord
    fun observeChallengeHistory(type: ChallengeType): Flow<List<ChallengeRecord>>
    suspend fun getCurrentStreak(type: ChallengeType): Int
    suspend fun getChallengeGame(record: ChallengeRecord): KillerSudokuGame
}

interface ProgressionRepository {
    fun observeStats(): Flow<UserStats>
    suspend fun getStats(): UserStats
    suspend fun updateStatsAfterGame(game: KillerSudokuGame)
    suspend fun grantChallengeRewards(rewardCoins: Int, rewardXp: Int)
    fun observePuzzleProfile(): Flow<PuzzleProfile>
    suspend fun getPuzzleProfile(): PuzzleProfile
    fun observeAchievements(): Flow<List<Achievement>>
    suspend fun checkAndUnlockAchievements(
        game: KillerSudokuGame,
        sameDevicePlayed: Boolean = false
    ): List<Achievement>
    fun observeEconomy(): Flow<EconomyState>
    suspend fun getEconomy(): EconomyState
    suspend fun spendCoins(amount: Int): Boolean
    suspend fun earnCoins(amount: Int)
    suspend fun unlockTheme(themeId: String): Boolean
}

interface PreferencesRepository {
    fun getUserPreferences(): Flow<com.killersudoku.domain.model.UserPreferences>
    suspend fun updatePreferences(transform: (com.killersudoku.domain.model.UserPreferences) -> com.killersudoku.domain.model.UserPreferences)
    suspend fun getCampaignLevel(difficulty: Difficulty): Int
    suspend fun advanceCampaignLevel(difficulty: Difficulty): Int
}
