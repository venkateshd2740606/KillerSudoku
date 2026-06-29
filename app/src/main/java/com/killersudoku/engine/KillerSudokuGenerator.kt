package com.killersudoku.engine

import com.killersudoku.domain.model.Difficulty
import com.killersudoku.domain.model.GenerationProfile
import com.killersudoku.domain.model.KillerCage
import com.killersudoku.domain.model.KillerSudokuLevel
import kotlin.random.Random

object KillerSudokuGenerator {

    fun generate(
        seed: Long,
        levelNumber: Int,
        difficulty: Difficulty,
        generationProfile: GenerationProfile = GenerationProfile()
    ): KillerSudokuLevel {
        var attemptSeed = seed
        repeat(64) {
            val level = buildLevel(attemptSeed, levelNumber, difficulty, generationProfile)
            if (KillerSudokuEngine.validateLevel(level)) return level
            attemptSeed++
        }
        return TutorialLevels.getTutorialLevel(0)!!.copy(
            seed = seed,
            levelNumber = levelNumber,
            difficulty = difficulty,
            isTutorial = false,
            isEndless = difficulty == Difficulty.ENDLESS
        )
    }

    fun generateForChallenge(seed: Long, levelNumber: Int, difficulty: Difficulty): KillerSudokuLevel =
        generate(seed, levelNumber, difficulty)

    fun seedFromLevelNumber(levelNumber: Int, difficulty: Difficulty): Long {
        val difficultyOffset = difficulty.ordinal * 100_000L
        return levelNumber.toLong() * 9973L + difficultyOffset + 42L
    }

    fun formatShareText(seed: Long, levelNumber: Int, difficulty: Difficulty): String =
        "Killer Sudoku • Level $levelNumber • ${difficulty.displayName} • Seed $seed"

    private fun buildLevel(
        seed: Long,
        levelNumber: Int,
        difficulty: Difficulty,
        profile: GenerationProfile
    ): KillerSudokuLevel {
        val random = Random(seed)
        val size = KillerSudokuLevel.GRID_SIZE
        val solution = generateSudoku(size, random) ?: return invalidLevel(seed, levelNumber, difficulty)
        val cages = createKillerCages(size, solution, random, profile.emptyTubeModifier)
        val givens = revealGivens(solution, difficulty, random, profile.colorCountModifier)
        return KillerSudokuLevel(
            seed = seed,
            levelNumber = levelNumber,
            difficulty = difficulty,
            cages = cages,
            solution = solution.toList(),
            givens = givens,
            isEndless = difficulty == Difficulty.ENDLESS
        )
    }

    private fun invalidLevel(seed: Long, levelNumber: Int, difficulty: Difficulty): KillerSudokuLevel =
        KillerSudokuLevel(
            seed = seed,
            levelNumber = levelNumber,
            difficulty = difficulty,
            cages = emptyList(),
            solution = emptyList()
        )

    private fun generateSudoku(size: Int, random: Random): IntArray? {
        val grid = IntArray(size * size)
        val digits = (1..size).toList()

        fun boxIndex(row: Int, col: Int): Int = (row / 3) * 3 + (col / 3)

        fun isValid(pos: Int, digit: Int): Boolean {
            val row = pos / size
            val col = pos % size
            val box = boxIndex(row, col)
            for (c in 0 until size) {
                if (c != col && grid[row * size + c] == digit) return false
            }
            for (r in 0 until size) {
                if (r != row && grid[r * size + col] == digit) return false
            }
            for (r in 0 until size) {
                for (c in 0 until size) {
                    if (r == row && c == col) continue
                    if (boxIndex(r, c) == box && grid[r * size + c] == digit) return false
                }
            }
            return true
        }

        fun backtrack(pos: Int): Boolean {
            if (pos == size * size) return true
            for (digit in digits.shuffled(random)) {
                if (!isValid(pos, digit)) continue
                grid[pos] = digit
                if (backtrack(pos + 1)) return true
                grid[pos] = 0
            }
            return false
        }

        return if (backtrack(0)) grid else null
    }

    private fun createKillerCages(
        size: Int,
        solution: IntArray,
        random: Random,
        densityModifier: Int
    ): List<KillerCage> {
        val assigned = BooleanArray(size * size)
        val cages = mutableListOf<KillerCage>()
        var cageId = 0
        val starts = (0 until size * size).shuffled(random)

        for (start in starts) {
            if (assigned[start]) continue
            val cageCells = mutableListOf(start)
            assigned[start] = true
            val targetSize = when {
                random.nextFloat() < 0.15f + densityModifier * 0.03f -> 1
                random.nextFloat() < 0.45f -> 2
                else -> random.nextInt(2, 5)
            }
            while (cageCells.size < targetSize) {
                val neighbors = cageCells
                    .flatMap { cell -> adjacentCells(cell, size).filter { !assigned[it] } }
                    .distinct()
                    .shuffled(random)
                if (neighbors.isEmpty()) break
                val next = neighbors.first()
                cageCells.add(next)
                assigned[next] = true
            }
            val sum = cageCells.sumOf { solution[it] }
            val labelCell = cageCells.minWith(compareBy({ it / size }, { it % size }))
            cages.add(KillerCage(cageId++, cageCells, sum, labelCell))
        }
        return cages
    }

    private fun adjacentCells(cellIndex: Int, size: Int): List<Int> {
        val row = cellIndex / size
        val col = cellIndex % size
        val neighbors = mutableListOf<Int>()
        if (row > 0) neighbors.add((row - 1) * size + col)
        if (row + 1 < size) neighbors.add((row + 1) * size + col)
        if (col > 0) neighbors.add(row * size + (col - 1))
        if (col + 1 < size) neighbors.add(row * size + (col + 1))
        return neighbors
    }

    private fun revealGivens(
        solution: IntArray,
        difficulty: Difficulty,
        random: Random,
        modifier: Int
    ): Map<Int, Int> {
        val ratio = when (difficulty) {
            Difficulty.BEGINNER -> 0.45f
            Difficulty.EASY -> 0.35f
            Difficulty.MEDIUM -> 0.28f
            Difficulty.HARD -> 0.22f
            Difficulty.EXPERT -> 0.16f
            Difficulty.MASTER -> 0.12f
            Difficulty.ENDLESS -> 0.25f
        } + modifier * 0.02f
        val count = (solution.size * ratio.coerceIn(0.1f, 0.5f)).toInt()
        return solution.indices.shuffled(random).take(count).associateWith { solution[it] }
    }
}
