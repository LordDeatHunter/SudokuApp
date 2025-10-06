package com.deathunter.sudoku.sudokus

import com.deathunter.sudoku.data.Vector2i
import kotlin.random.Random

class Sudoku9x9 {
    private var board = Array(9) { IntArray(9) }
    private var initialBoard = Array(9) { IntArray(9) }
    private var solvedBoard = Array(9) { IntArray(9) }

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
                if (currentCell != cell && board[currentCell.y][currentCell.x] == value) {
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
            if (currentCell != cell && board[cell.y][x] == value) {
                return false
            }
        }
        return true
    }

    fun checkColumnValidity(cell: Vector2i, value: Int): Boolean {
        if (value == 0) return true

        for (y in 0 until 9) {
            val currentCell = Vector2i(cell.x, y)
            if (currentCell != cell && board[y][cell.x] == value) {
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

        board[cell.y][cell.x] = 0
        return true
    }

    fun solve(cell: Vector2i = Vector2i(0, 0)): Boolean {
        for (y in 0 until 9) {
            for (x in 0 until 9) {
                if (board[y][x] != 0) continue

                for (num in 1..9) {
                    val cell = Vector2i(x, y)
                    if (!checkValidity(cell, num)) continue

                    board[y][x] = num
                    if (solve()) return true
                    board[y][x] = 0
                }
                return false
            }
        }
        return true
    }

    fun cloneBoard(): Array<IntArray> {
        return board.map { it.clone() }.toTypedArray()
    }

    fun generate() {
        board = Array(9) { IntArray(9) }
        initialBoard = Array(9) { IntArray(9) }
        solvedBoard = Array(9) { IntArray(9) }

        val initialFilled = 11

        (0 until initialFilled).forEach { _ ->
            var cell: Vector2i
            var value: Int
            do {
                cell = getRandomCell()
                value = Random.nextInt(1, 10)
            } while (getCell(cell) != 0 || !checkValidity(cell, value))

            setCell(cell, value)
        }

        solve()
        solvedBoard = cloneBoard()

        val holesToDig = 81 - 30
        (0 until holesToDig).forEach { _ ->
            var cell: Vector2i
            do {
                cell = getRandomCell()
            } while (!tryDigHole(cell))
        }

        initialBoard = cloneBoard()
    }

    init {
        generate()
    }
}
