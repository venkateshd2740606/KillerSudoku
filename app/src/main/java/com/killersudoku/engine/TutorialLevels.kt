package com.killersudoku.engine

import com.killersudoku.domain.model.Difficulty
import com.killersudoku.domain.model.KillerCage
import com.killersudoku.domain.model.KillerSudokuLevel

object TutorialLevels {

    val all: List<KillerSudokuLevel> = listOf(
        level1Intro(),
        level2SmallCages(),
        level3MoreCages(),
        level4Practice(),
        level5Challenge()
    )

    fun getTutorialLevel(index: Int): KillerSudokuLevel? = all.getOrNull(index)

    private fun level1Intro(): KillerSudokuLevel {
        val solution = sampleSolution()
        return buildLevel(
            seed = 1,
            levelNumber = 1,
            difficulty = Difficulty.BEGINNER,
            solution = solution,
            cages = listOf(
                cage(0, listOf(0, 1), 7),
                cage(1, listOf(2), 9),
                cage(2, listOf(3), 4),
                cage(3, listOf(4, 5), 16),
                cage(4, listOf(6, 7), 10),
                cage(5, listOf(8), 5)
            ),
            givens = mapOf(0 to 3, 8 to 5, 40 to 7)
        )
    }

    private fun level2SmallCages(): KillerSudokuLevel {
        val solution = sampleSolution()
        return buildLevel(
            seed = 2,
            levelNumber = 2,
            difficulty = Difficulty.BEGINNER,
            solution = solution,
            cages = topLeftCages(solution),
            givens = mapOf(0 to 3, 10 to 6)
        )
    }

    private fun level3MoreCages(): KillerSudokuLevel {
        val solution = sampleSolution()
        return buildLevel(
            seed = 3,
            levelNumber = 3,
            difficulty = Difficulty.EASY,
            solution = solution,
            cages = fullCageSet(solution).take(12),
            givens = mapOf(4 to 8)
        )
    }

    private fun level4Practice(): KillerSudokuLevel {
        val solution = sampleSolution()
        return buildLevel(
            seed = 4,
            levelNumber = 4,
            difficulty = Difficulty.EASY,
            solution = solution,
            cages = fullCageSet(solution).take(18),
            givens = emptyMap()
        )
    }

    private fun level5Challenge(): KillerSudokuLevel {
        val solution = sampleSolution()
        return buildLevel(
            seed = 5,
            levelNumber = 5,
            difficulty = Difficulty.MEDIUM,
            solution = solution,
            cages = fullCageSet(solution),
            givens = emptyMap()
        )
    }

    private fun sampleSolution(): List<Int> = listOf(
        3, 4, 9, 8, 7, 1, 2, 5, 6,
        6, 7, 1, 2, 5, 3, 8, 9, 4,
        2, 5, 8, 9, 4, 6, 7, 1, 3,
        1, 3, 2, 4, 6, 8, 5, 7, 9,
        9, 8, 7, 5, 1, 2, 4, 6, 3,
        4, 6, 5, 7, 3, 9, 1, 2, 8,
        7, 1, 3, 6, 2, 4, 9, 8, 5,
        8, 9, 4, 1, 3, 5, 6, 2, 7,
        5, 2, 6, 3, 8, 7, 4, 9, 1
    )

    private fun topLeftCages(solution: List<Int>): List<KillerCage> = listOf(
        cage(0, listOf(0, 1, 9), solution[0] + solution[1] + solution[9]),
        cage(1, listOf(2), solution[2]),
        cage(2, listOf(3, 4), solution[3] + solution[4]),
        cage(3, listOf(5, 6), solution[5] + solution[6]),
        cage(4, listOf(7, 8), solution[7] + solution[8]),
        cage(5, listOf(10, 11), solution[10] + solution[11])
    )

    private fun fullCageSet(solution: List<Int>): List<KillerCage> {
        val cages = mutableListOf<KillerCage>()
        var id = 0
        val cells = (0 until 81).toList()
        var index = 0
        while (index < cells.size) {
            val size = when {
                index % 7 == 0 -> 1
                index % 3 == 0 -> 2
                else -> 3
            }.coerceAtMost(cells.size - index)
            val group = cells.subList(index, index + size)
            cages.add(cage(id++, group, group.sumOf { solution[it] }))
            index += size
        }
        return cages
    }

    private fun cage(id: Int, cells: List<Int>, target: Int): KillerCage {
        val labelCell = cells.minWith(compareBy({ it / 9 }, { it % 9 }))
        return KillerCage(id, cells, target, labelCell)
    }

    private fun buildLevel(
        seed: Long,
        levelNumber: Int,
        difficulty: Difficulty,
        solution: List<Int>,
        cages: List<KillerCage>,
        givens: Map<Int, Int>
    ): KillerSudokuLevel = KillerSudokuLevel(
        seed = seed,
        levelNumber = levelNumber,
        difficulty = difficulty,
        isTutorial = true,
        cages = cages,
        solution = solution,
        givens = givens
    )
}
