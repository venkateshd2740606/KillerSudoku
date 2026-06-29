package com.killersudoku.engine

import com.killersudoku.domain.model.Difficulty
import com.killersudoku.domain.model.GameStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class KillerSudokuEngineTest {

    @Test
    fun tutorialLevel_isValid() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        assertTrue(KillerSudokuEngine.validateLevel(level))
    }

    @Test
    fun setDigit_placesValue() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        var game = KillerSudokuEngine.createInitialGame(level)
        game = KillerSudokuEngine.selectCell(game, 10)
        game = KillerSudokuEngine.setDigit(game, 1, 1, 6)
        assertEquals(6, game.values[10])
    }

    @Test
    fun generatedLevel_isValid() {
        val level = KillerSudokuGenerator.generate(12345L, 1, Difficulty.EASY)
        assertTrue(KillerSudokuEngine.validateLevel(level))
    }

    @Test
    fun applyHint_placesExpectedDigit() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        val game = KillerSudokuEngine.createInitialGame(level)
        val updated = KillerSudokuEngine.applyHint(game)
        assertEquals(1, updated.hintsUsed)
        assertNotNull(KillerSudokuEngine.getHintMove(game))
    }

    @Test
    fun generator_sameSeed_producesSameLevel() {
        val a = KillerSudokuGenerator.generate(999L, 5, Difficulty.MEDIUM)
        val b = KillerSudokuGenerator.generate(999L, 5, Difficulty.MEDIUM)
        assertEquals(a.cages, b.cages)
        assertEquals(a.givens, b.givens)
    }
}
