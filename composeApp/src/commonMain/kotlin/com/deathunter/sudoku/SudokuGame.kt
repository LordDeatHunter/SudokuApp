package com.deathunter.sudoku

import com.deathunter.sudoku.data.Vector2i
import com.deathunter.sudoku.data.minus
import com.deathunter.sudoku.data.rem

class SudokuGame {
    private var board = Array(9) { IntArray(9) }
    private var fullBoard = Array(9) { IntArray(9) }
    private var initialBoard = Array(9) { IntArray(9) }

    init {
        generateNewGame()
    }

    fun generateNewGame() {
        fullBoard = arrayOf(
            intArrayOf(5, 3, 4, 6, 7, 8, 9, 1, 2),
            intArrayOf(6, 7, 2, 1, 9, 5, 3, 4, 8),
            intArrayOf(1, 9, 8, 3, 4, 2, 5, 6, 7),
            intArrayOf(8, 5, 9, 7, 6, 1, 4, 2, 3),
            intArrayOf(4, 2, 6, 8, 5, 3, 7, 9, 1),
            intArrayOf(7, 1, 3, 9, 2, 4, 8, 5, 6),
            intArrayOf(9, 6, 1, 5, 3, 7, 2, 8, 4),
            intArrayOf(2, 8, 7, 4, 1, 9, 6, 3, 5),
            intArrayOf(3, 4, 5, 2, 8, 6, 1, 7, 9)
        )

        val puzzle = arrayOf(
            intArrayOf(5, 3, 0, 0, 7, 0, 0, 0, 0),
            intArrayOf(6, 0, 0, 1, 9, 5, 0, 0, 0),
            intArrayOf(0, 9, 8, 0, 0, 0, 0, 6, 0),
            intArrayOf(8, 0, 0, 0, 6, 0, 0, 0, 3),
            intArrayOf(4, 0, 0, 8, 0, 3, 0, 0, 1),
            intArrayOf(7, 0, 0, 0, 2, 0, 0, 0, 6),
            intArrayOf(0, 6, 0, 0, 0, 0, 2, 8, 0),
            intArrayOf(0, 0, 0, 4, 1, 9, 0, 0, 5),
            intArrayOf(0, 0, 0, 0, 8, 0, 0, 7, 9)
        )

        for (i in 0..8) {
            for (j in 0..8) {
                board[i][j] = puzzle[i][j]
                initialBoard[i][j] = puzzle[i][j]
            }
        }
    }

    fun getBoard(): Array<IntArray> = board

    fun getCell(cell: Vector2i): Int = board[cell.y][cell.x]

    fun setCell(cell: Vector2i, value: Int): Boolean {
        if (initialBoard[cell.y][cell.x] != 0) return false

        board[cell.y][cell.x] = value
        return true
    }

    fun isInitialCell(cell: Vector2i): Boolean = initialBoard[cell.y][cell.x] != 0

    fun isValidMove(cell: Vector2i, num: Int): Boolean {
        if (num == 0) return true

        for (x in 0..8) {
            if (x != cell.x && board[cell.y][x] == num) return false
        }

        for (y in 0..8) {
            if (y != cell.y && board[y][cell.x] == num) return false
        }

        val startCell = cell - cell % 3
        for (i in 0..2) {
            for (j in 0..2) {
                val currentCell = Vector2i.from(startCell.x + j, startCell.y + i)
                if (currentCell != cell &&
                    board[currentCell.y][currentCell.x] == num) {
                    return false
                }
            }
        }

        return true
    }

    fun isValidSolution(): Boolean {
        for (y in 0..8) {
            for (x in 0..8) {
                if (board[y][x] != fullBoard[y][x]) return false
            }
        }

        return true
    }

    fun isBoardFull(): Boolean {
        for (i in 0..8) {
            for (j in 0..8) {
                if (board[i][j] == 0) return false
            }
        }
        return true
    }
}