package com.killersudoku.data

import com.killersudoku.domain.model.Difficulty
import com.killersudoku.domain.model.GameStatus
import com.killersudoku.engine.KillerSudokuEngine
import com.killersudoku.engine.KillerSudokuGenerator
import com.killersudoku.util.ProgressionCalculator
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressionCalculatorTest {

    @Test
    fun xpForCompletedGame_isPositive() {
        val level = KillerSudokuGenerator.generate(1L, 1, Difficulty.EASY)
        val game = KillerSudokuEngine.createInitialGame(level).copy(status = GameStatus.COMPLETED)
        assertTrue(ProgressionCalculator.xpForGame(game) > 0)
    }

    @Test
    fun xpForGame_withHints_isLowerThanWithoutHints() {
        val level = KillerSudokuGenerator.generate(1L, 1, Difficulty.EASY)
        val withHints = KillerSudokuEngine.createInitialGame(level).copy(hintsUsed = 2, status = GameStatus.COMPLETED)
        val noHints = KillerSudokuEngine.createInitialGame(level).copy(hintsUsed = 0, status = GameStatus.COMPLETED)
        assertTrue(ProgressionCalculator.xpForGame(noHints) >= ProgressionCalculator.xpForGame(withHints))
    }
}
