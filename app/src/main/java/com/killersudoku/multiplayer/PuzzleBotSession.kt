package com.killersudoku.multiplayer

import com.killersudoku.domain.model.Difficulty
import com.killersudoku.domain.model.KillerSudokuGame
import com.killersudoku.domain.model.MultiplayerMode
import com.killersudoku.domain.model.MultiplayerSession
import com.killersudoku.engine.KillerSudokuEngine
import com.killersudoku.engine.KillerSudokuGenerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PuzzleBotSession @Inject constructor() {
    private val _session = MutableStateFlow<MultiplayerSession?>(null)
    val session: StateFlow<MultiplayerSession?> = _session.asStateFlow()

    private var playerGame: KillerSudokuGame? = null
    private var botGame: KillerSudokuGame? = null
    private var playerName = "You"
    private val botName = "AI Bot"

    fun start(player: String, difficulty: Difficulty, seed: Long = System.currentTimeMillis()) {
        playerName = player
        val level = KillerSudokuGenerator.generate(seed, 1, difficulty)
        val game = KillerSudokuEngine.createInitialGame(level)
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

    fun getPlayerGame(): KillerSudokuGame? = playerGame

    fun applyPlayerDigit(row: Int, col: Int, digit: Int): KillerSudokuGame? {
        val game = playerGame ?: return null
        val updated = KillerSudokuEngine.setDigit(game, row, col, digit)
        playerGame = updated
        botGame = updated
        return updated
    }

    fun applyBotMove(): KillerSudokuGame? {
        val game = botGame ?: return null
        val hint = KillerSudokuEngine.getHintMove(game) ?: return game
        val updated = KillerSudokuEngine.setDigit(game, hint.first, hint.second, hint.third)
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
        _session.value = session.copy(localScore = session.localScore + 1, activePlayerName = playerName)
        startNewRound(session)
    }

    fun onBotWon() {
        val session = _session.value ?: return
        _session.value = session.copy(remoteScore = session.remoteScore + 1, activePlayerName = playerName)
        startNewRound(session)
    }

    private fun startNewRound(session: MultiplayerSession) {
        val newSeed = session.seed + session.localScore + session.remoteScore
        val level = KillerSudokuGenerator.generate(
            newSeed,
            session.localScore + session.remoteScore + 1,
            session.difficulty
        )
        val game = KillerSudokuEngine.createInitialGame(level)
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
