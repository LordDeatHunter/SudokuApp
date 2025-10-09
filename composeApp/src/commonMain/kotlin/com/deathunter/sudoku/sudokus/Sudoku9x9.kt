package com.deathunter.sudoku.sudokus

import com.deathunter.sudoku.data.Vector2i
import kotlinx.coroutines.*
import kotlin.coroutines.cancellation.CancellationException
import kotlin.random.Random

class Sudoku9x9 {
    private var board = Array(9) { IntArray(9) }
    private var initialBoard = Array(9) { IntArray(9) }
    private var solvedBoard = Array(9) { IntArray(9) }
    private var generationJob: Job? = null
    var onGenerationComplete: (() -> Unit)? = null

    init {
        generateAsync(Difficulty.MEDIUM)
    }

    fun setCell(cell: Vector2i, value: Int) {
        board[cell.y][cell.x] = value
    }

    fun getCell(cell: Vector2i): Int = board[cell.y][cell.x]

    fun getInitialCell(cell: Vector2i): Int = initialBoard[cell.y][cell.x]

    fun getRandomCell(): Vector2i {
        val x = Random.nextInt(0, 9)
        val y = Random.nextInt(0, 9)
        return Vector2i(x, y)
    }

    fun cellToRegionPosition(cell: Vector2i): Vector2i {
        val regionX = cell.x / 3
        val regionY = cell.y / 3
        return Vector2i(regionX, regionY)
    }

    fun checkRegionValidity(cell: Vector2i, value: Int): Boolean {
        if (value == 0) return true

        val regionPos = cellToRegionPosition(cell)
        val startX = regionPos.x * 3
        val startY = regionPos.y * 3

        for (y in 0 until 3) {
            for (x in 0 until 3) {
                val currentCell = Vector2i(startX + x, startY + y)
                if (currentCell != cell && getCell(currentCell) == value) {
                    return false
                }
            }
        }
        return true
    }

    fun checkRowValidity(cell: Vector2i, value: Int): Boolean {
        if (value == 0) return true

        for (x in 0 until 9) {
            val currentCell = Vector2i(x, cell.y)
            if (currentCell != cell && getCell(currentCell) == value) {
                return false
            }
        }
        return true
    }

    fun checkColumnValidity(cell: Vector2i, value: Int): Boolean {
        if (value == 0) return true

        for (y in 0 until 9) {
            val currentCell = Vector2i(cell.x, y)
            if (currentCell != cell && getCell(currentCell) == value) {
                return false
            }
        }
        return true
    }

    fun checkValidity(cell: Vector2i, value: Int): Boolean =
        checkRowValidity(cell, value) &&
                checkColumnValidity(cell, value) &&
                checkRegionValidity(cell, value)

    fun checkCorrectness(cell: Vector2i, value: Int): Boolean = solvedBoard[cell.y][cell.x] == value

    fun tryDigHole(cell: Vector2i): Boolean {
        val solutions = mutableListOf<Int>()
        for (num in 1..9) {
            if (checkValidity(cell, num)) {
                solutions.add(num)
            }
        }
        if (solutions.size != 1) return false

        setCell(cell, 0)
        return true
    }

    suspend fun solve(): Boolean {
        for (y in 0 until 9) {
            for (x in 0 until 9) {
                currentCoroutineContext().ensureActive()

                val cell = Vector2i(x, y)
                if (getCell(cell) != 0) continue

                for (num in 1..9) {
                    currentCoroutineContext().ensureActive()

                    if (!checkValidity(cell, num)) continue

                    setCell(cell, num)
                    if (solve()) return true
                    setCell(cell, 0)
                }
                return false
            }
        }
        return true
    }

    fun cloneBoard(): Array<IntArray> {
        return board.map { it.clone() }.toTypedArray()
    }

    private suspend fun generate(difficulty: Difficulty) = withContext(Dispatchers.Default) {
        board = Array(9) { IntArray(9) }
        initialBoard = Array(9) { IntArray(9) }
        solvedBoard = Array(9) { IntArray(9) }

        coroutineContext.ensureActive()

        val initialFilled = 11

        repeat(initialFilled) {
            ensureActive()

            var cell: Vector2i
            var value: Int
            do {
                ensureActive()
                cell = getRandomCell()
                value = Random.nextInt(1, 10)
            } while (getCell(cell) != 0 || !checkValidity(cell, value))

            setCell(cell, value)
        }

        coroutineContext.ensureActive()

        solve()
        solvedBoard = cloneBoard()

        coroutineContext.ensureActive()

        val allIndexes = (0 until 81).toMutableList().shuffled()
        val holesToDig = Random.nextInt(difficulty.minHoles, difficulty.maxHoles + 1)

        var dugHoles = 0

        for (i in 0 until 81) {
            coroutineContext.ensureActive()

            if (dugHoles >= holesToDig) break

            val index = allIndexes[i]
            val cell = Vector2i(index % 9, index / 9)
            if (getCell(cell) == 0) continue
            if (tryDigHole(cell)) dugHoles++
        }

        initialBoard = cloneBoard()
    }

    fun cancelGeneration() {
        generationJob?.cancel()
    }

    fun generateAsync(difficulty: Difficulty) {
        cancelGeneration()
        generationJob = CoroutineScope(Dispatchers.Default).launch {
            try {
                generate(difficulty)
                withContext(Dispatchers.Main) { onGenerationComplete?.invoke() }
            } catch (_: CancellationException) { }
        }
    }

    enum class Difficulty(val minHoles: Int, val maxHoles: Int) {
        EXTREMELY_EASY(10, 30),
        EASY(32, 45),
        MEDIUM(46, 49),
        DIFFICULT(50, 53),
        EVIL(54, 59),
    }
}
