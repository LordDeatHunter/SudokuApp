package com.deathunter.sudoku

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var sudokuView: SudokuView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        sudokuView = findViewById(R.id.sudokuView)

        findViewById<Button>(R.id.btnNewGame).setOnClickListener {
            sudokuView.generateNewGame()
            Toast.makeText(this, "New game started!", Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.btnValidate).setOnClickListener {
            when {
                sudokuView.isValidSolution() -> {
                    Toast.makeText(this, "Game won!", Toast.LENGTH_LONG).show()
                }

                sudokuView.isBoardFull() -> {
                    Toast.makeText(this, "Invalid solution, try again!", Toast.LENGTH_SHORT).show()
                }

                else -> {
                    Toast.makeText(this, "Missing numbers, keep going!", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
