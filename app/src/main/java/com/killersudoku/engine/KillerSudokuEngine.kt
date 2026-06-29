package com.killersudoku.engine

import com.killersudoku.domain.model.GameStatus
import com.killersudoku.domain.model.KillerCage
import com.killersudoku.domain.model.KillerSudokuGame
import com.killersudoku.domain.model.KillerSudokuLevel

object KillerSudokuEngine {

    fun createInitialGame(level: KillerSudokuLevel): KillerSudokuGame = KillerSudokuGame(
        level = level,
        values = level.givens
    )

    fun cellIndex(level: KillerSudokuLevel, row: Int, col: Int): Int = row * level.size + col

    fun rowCol(level: KillerSudokuLevel, cellIndex: Int): Pair<Int, Int> =
        cellIndex / level.size to cellIndex % level.size

    fun selectCell(game: KillerSudokuGame, cellIndex: Int): KillerSudokuGame {
        if (cellIndex !in 0 until game.level.cellCount) return game
        return game.copy(selectedCellIndex = cellIndex, lastPlayedAt = System.currentTimeMillis())
    }

    fun setDigit(game: KillerSudokuGame, row: Int, col: Int, digit: Int): KillerSudokuGame {
        if (game.status != GameStatus.IN_PROGRESS) return game
        val level = game.level
        if (row !in 0 until level.size || col !in 0 until level.size) return game
        if (digit !in 1..level.size) return game

        val cellIndex = cellIndex(level, row, col)
        if (cellIndex in level.givens) return game

        val previous = game.values[cellIndex]
        val newValues = game.values.toMutableMap()
        newValues[cellIndex] = digit
        val moveIncrement = if (previous == digit) 0 else 1

        var updated = game.copy(
            values = newValues,
            selectedCellIndex = cellIndex,
            moves = game.moves + moveIncrement,
            lastPlayedAt = System.currentTimeMillis()
        )

        if (isGridFilled(updated) && validateComplete(updated)) {
            updated = markCompleted(updated)
        }
        return updated
    }

    fun clearDigit(game: KillerSudokuGame, cellIndex: Int): KillerSudokuGame {
        if (game.status != GameStatus.IN_PROGRESS) return game
        if (cellIndex in game.level.givens) return game
        if (!game.values.containsKey(cellIndex)) return game

        val newValues = game.values.toMutableMap()
        newValues.remove(cellIndex)
        return game.copy(
            values = newValues,
            moves = game.moves + 1,
            lastPlayedAt = System.currentTimeMillis()
        )
    }

    fun isGridFilled(game: KillerSudokuGame): Boolean =
        game.level.cellCount > 0 && game.values.size == game.level.cellCount

    fun isWon(game: KillerSudokuGame): Boolean = game.status == GameStatus.COMPLETED

    fun validatePartial(game: KillerSudokuGame): Boolean {
        val level = game.level
        for ((cellIndex, digit) in game.values) {
            if (digit !in 1..level.size) return false
            val (row, col) = rowCol(level, cellIndex)
            for (c in 0 until level.size) {
                if (c == col) continue
                if (game.values[cellIndex(level, row, c)] == digit) return false
            }
            for (r in 0 until level.size) {
                if (r == row) continue
                if (game.values[cellIndex(level, r, col)] == digit) return false
            }
            val boxRow = (row / 3) * 3
            val boxCol = (col / 3) * 3
            for (r in boxRow until boxRow + 3) {
                for (c in boxCol until boxCol + 3) {
                    if (r == row && c == col) continue
                    if (game.values[cellIndex(level, r, c)] == digit) return false
                }
            }
            val cage = level.cageAt(cellIndex)
            if (cage != null) {
                for (other in cage.cells) {
                    if (other == cellIndex) continue
                    if (game.values[other] == digit) return false
                }
            }
        }
        return true
    }

    fun validateComplete(game: KillerSudokuGame): Boolean {
        if (!isGridFilled(game)) return false
        if (!validatePartial(game)) return false
        for (cage in game.level.cages) {
            val digits = cage.cells.map { game.values[it] ?: return false }
            if (digits.sum() != cage.target) return false
        }
        return true
    }

    fun cageLabel(cage: KillerCage): String = cage.target.toString()

    fun getHintMove(game: KillerSudokuGame): Triple<Int, Int, Int>? {
        if (isWon(game)) return null
        val level = game.level
        for (cellIndex in 0 until level.cellCount) {
            if (cellIndex in level.givens) continue
            val expected = level.solution.getOrNull(cellIndex) ?: continue
            if (game.values[cellIndex] != expected) {
                val (row, col) = rowCol(level, cellIndex)
                return Triple(row, col, expected)
            }
        }
        return null
    }

    fun applyHint(game: KillerSudokuGame): KillerSudokuGame {
        val hint = getHintMove(game) ?: return game
        return setDigit(game, hint.first, hint.second, hint.third)
            .copy(hintsUsed = game.hintsUsed + 1)
    }

    fun validateLevel(level: KillerSudokuLevel): Boolean {
        if (level.size != KillerSudokuLevel.GRID_SIZE) return false
        if (level.solution.size != level.cellCount) return false
        if (level.solution.any { it !in 1..level.size }) return false
        if (level.cages.isEmpty()) return false
        if (level.isTutorial) return true

        val assigned = BooleanArray(level.cellCount)
        for (cage in level.cages) {
            if (cage.cells.isEmpty()) return false
            for (cell in cage.cells) {
                if (cell !in 0 until level.cellCount) return false
                if (assigned[cell]) return false
                assigned[cell] = true
            }
            val digits = cage.cells.map { level.solution[it] }
            if (digits.sum() != cage.target) return false
            if (digits.distinct().size != digits.size) return false
        }
        if (assigned.any { !it }) return false

        val probeValues = level.solution.mapIndexed { index, digit -> index to digit }.toMap()
        val probe = KillerSudokuGame(level = level, values = probeValues)
        if (!validateComplete(probe)) return false
        return !isWon(createInitialGame(level))
    }

    fun optimalMoveCount(game: KillerSudokuGame): Int =
        (game.level.cellCount - game.level.givens.size).coerceAtLeast(1)

    fun turnEnded(previous: KillerSudokuGame, updated: KillerSudokuGame): Boolean =
        updated.moves > previous.moves && !updated.isCompleted

    fun isSameCage(level: KillerSudokuLevel, cellA: Int, cellB: Int): Boolean {
        val cageA = level.cageAt(cellA) ?: return false
        return cellB in cageA.cells
    }

    private fun markCompleted(game: KillerSudokuGame): KillerSudokuGame = game.copy(
        status = GameStatus.COMPLETED,
        completedAt = System.currentTimeMillis(),
        lastPlayedAt = System.currentTimeMillis()
    )
}
