package com.deathunter.sudoku

import com.deathunter.sudoku.data.Vector2i
import com.deathunter.sudoku.sudokus.Sudoku9x9

class SudokuGame {
    private var board = Sudoku9x9()

    fun generateNewGame() {
        board.generate()
    }

    fun getCell(cell: Vector2i): Int = board.getCell(cell)

    fun setCell(cell: Vector2i, value: Int): Boolean {
        if (board.getCell(cell) != 0) return false

        board.setCell(cell, value)
        return true
    }

    fun isInitialCell(cell: Vector2i): Boolean = board.getInitialCell(cell) != 0

    fun isValidMove(cell: Vector2i, num: Int) = num == 0 || board.checkValidity(cell, num)

    fun isValidSolution(): Boolean {
        for (y in 0..8) {
            for (x in 0..8) {
                val cell = Vector2i(x, y)
                if (!board.checkCorrectness(cell, board.getCell(cell))) return false
            }
        }

        return true
    }

    fun isBoardFull(): Boolean {
        for (i in 0..8) {
            for (j in 0..8) {
                if (board.getCell(Vector2i(j, i)) == 0) return false
            }
        }
        return true
    }
}
